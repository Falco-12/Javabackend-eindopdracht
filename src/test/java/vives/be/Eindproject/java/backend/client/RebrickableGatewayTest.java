package vives.be.Eindproject.java.backend.client;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import vives.be.Eindproject.java.backend.dto.SetSearchRequest;
import vives.be.Eindproject.java.backend.exception.ExternalApiException;
import vives.be.Eindproject.java.backend.exception.UnusableExternalDataException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(components = { RebrickableConfig.class, RebrickableGateway.class }, properties = {
		"rebrickable.base-url=https://rebrickable.test/api/v3",
		"rebrickable.api-key=test-key" })
class RebrickableGatewayTest {

	private static final String SET_URL = "https://rebrickable.test/api/v3/lego/sets/10295-1/";

	private static final String LIST_URL = "https://rebrickable.test/api/v3/lego/sets/";

	@Autowired
	private RebrickableGateway gateway;

	@Autowired
	private MockRestServiceServer server;

	@Test
	void findSetSendsTheApiKeyAndMapsTheResponse() {
		server.expect(requestTo(SET_URL))
				.andExpect(header("Authorization", "key test-key"))
				.andRespond(withSuccess("""
						{"set_num":"10295-1","name":"Porsche 911","year":2021,"num_parts":1458,
						 "set_img_url":"https://img.test/10295.jpg","theme_id":673}
						""", MediaType.APPLICATION_JSON));

		assertThat(gateway.findSet("10295-1")).contains(
				new RebrickableSet("10295-1", "Porsche 911", 2021, 1458, "https://img.test/10295.jpg"));
		server.verify();
	}

	@Test
	void unknownSetGivesAnEmptyResult() {
		server.expect(requestTo(SET_URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));

		assertThat(gateway.findSet("10295-1")).isEmpty();
	}

	@Test
	void incompleteSetDataIsUnusable() {
		server.expect(requestTo(SET_URL))
				.andRespond(withSuccess("""
						{"set_num":"10295-1"}
						""", MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> gateway.findSet("10295-1")).isInstanceOf(UnusableExternalDataException.class);
	}

	@Test
	void serverErrorBecomesExternalApiException() {
		server.expect(requestTo(SET_URL)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

		assertThatThrownBy(() -> gateway.findSet("10295-1")).isInstanceOf(ExternalApiException.class);
	}

	@Test
	void rejectedApiKeyBecomesExternalApiException() {
		server.expect(requestTo(SET_URL)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

		assertThatThrownBy(() -> gateway.findSet("10295-1")).isInstanceOf(ExternalApiException.class);
	}

	@Test
	void timeoutBecomesExternalApiException() {
		server.expect(requestTo(SET_URL)).andRespond(withException(new SocketTimeoutException("timeout")));

		assertThatThrownBy(() -> gateway.findSet("10295-1")).isInstanceOf(ExternalApiException.class);
	}

	@Test
	void listWithoutSearchTermRequestsAllSets() {
		server.expect(requestTo(LIST_URL + "?page=2&page_size=50"))
				.andRespond(withSuccess("""
						{"count":51,"results":[{"set_num":"10295-1","name":"Porsche 911"}]}
						""", MediaType.APPLICATION_JSON));

		RebrickableSearchResult result = gateway.listSets(search(null), 2, 50).orElseThrow();

		assertThat(result.count()).isEqualTo(51);
		assertThat(result.results()).extracting(RebrickableSet::setNumber).containsExactly("10295-1");
		server.verify();
	}

	@Test
	void searchReturnsOnlyUsableSets() {
		server.expect(requestTo(LIST_URL + "?search=porsche&page=1&page_size=20"))
				.andRespond(withSuccess("""
						{"count":2,"results":[{"set_num":"10295-1","name":"Porsche 911"},{"set_num":"1-1"}]}
						""", MediaType.APPLICATION_JSON));

		assertThat(gateway.listSets(search("porsche"), 1, 20).orElseThrow().results())
				.extracting(RebrickableSet::setNumber)
				.containsExactly("10295-1");
	}

	@Test
	void filtersAndSortOrderAreTranslatedForRebrickable() {
		server.expect(requestTo(LIST_URL + "?theme_id=158&min_year=2000&max_year=2020&min_parts=10&max_parts=500"
				+ "&ordering=-num_parts&page=1&page_size=20"))
				.andRespond(withSuccess("""
						{"count":0,"results":[]}
						""", MediaType.APPLICATION_JSON));

		gateway.listSets(new SetSearchRequest(null, 158, 2000, 2020, 10, 500, "-parts"), 1, 20);

		server.verify();
	}

	@Test
	void themesAreMapped() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/themes/?page_size=1000"))
				.andRespond(withSuccess("""
						{"results":[{"id":1,"parent_id":null,"name":"Technic"},{"id":2}]}
						""", MediaType.APPLICATION_JSON));

		assertThat(gateway.listThemes()).containsExactly(new RebrickableTheme(1, null, "Technic"));
	}

	@Test
	void partsAreMappedAndSparesAreDropped() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/10295-1/parts/?page_size=1000"))
				.andRespond(withSuccess("""
						{"results":[
						 {"part":{"part_num":"3001","name":"Brick 2 x 4","part_img_url":"https://img.test/3001.jpg"},
						  "color":{"id":4,"name":"Red","rgb":"C91A09"},"quantity":6,"is_spare":false},
						 {"part":{"part_num":"3002","name":"Brick 2 x 3","part_img_url":null},
						  "color":{"id":4,"name":"Red","rgb":"C91A09"},"quantity":1,"is_spare":true},
						 {"part":{"part_num":"3003"},"quantity":2}
						]}
						""", MediaType.APPLICATION_JSON));

		assertThat(gateway.listParts("10295-1")).hasValueSatisfying(parts -> assertThat(parts).containsExactly(
				new RebrickableSetPart(
						new RebrickablePart("3001", "Brick 2 x 4", "https://img.test/3001.jpg"),
						new RebrickableColor(4, "Red", "C91A09"), 6, false)));
	}

	@Test
	void partsOfAnUnknownSetGiveAnEmptyResult() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/10295-1/parts/?page_size=1000"))
				.andRespond(withStatus(HttpStatus.NOT_FOUND));

		assertThat(gateway.listParts("10295-1")).isEmpty();
	}

	@Test
	void partsFailureBecomesAnExternalApiException() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/10295-1/parts/?page_size=1000"))
				.andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

		assertThatThrownBy(() -> gateway.listParts("10295-1")).isInstanceOf(ExternalApiException.class);
	}

	@Test
	void partsWithoutResultsAreUnusable() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/10295-1/parts/?page_size=1000"))
				.andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> gateway.listParts("10295-1")).isInstanceOf(UnusableExternalDataException.class);
	}

	@Test
	void pageThatDoesNotExistGivesAnEmptyResult() {
		server.expect(requestTo(LIST_URL + "?page=999&page_size=20")).andRespond(withStatus(HttpStatus.NOT_FOUND));

		assertThat(gateway.listSets(search(null), 999, 20)).isEmpty();
	}

	@Test
	void listWithoutResultsIsUnusable() {
		server.expect(requestTo(LIST_URL + "?page=1&page_size=20"))
				.andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> gateway.listSets(search(null), 1, 20)).isInstanceOf(UnusableExternalDataException.class);
	}

	@Test
	void failingListBecomesExternalApiException() {
		server.expect(requestTo(LIST_URL + "?page=1&page_size=20"))
				.andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

		assertThatThrownBy(() -> gateway.listSets(search(null), 1, 20)).isInstanceOf(ExternalApiException.class);
	}

	private static SetSearchRequest search(String term) {
		return new SetSearchRequest(term, null, null, null, null, null, null);
	}
}

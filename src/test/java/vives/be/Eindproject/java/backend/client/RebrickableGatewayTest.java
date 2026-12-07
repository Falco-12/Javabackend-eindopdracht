package vives.be.Eindproject.java.backend.client;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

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
	void searchReturnsOnlyUsableSets() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/?search=porsche&page_size=20"))
				.andRespond(withSuccess("""
						{"count":2,"results":[{"set_num":"10295-1","name":"Porsche 911"},{"set_num":"1-1"}]}
						""", MediaType.APPLICATION_JSON));

		assertThat(gateway.searchSets("porsche")).extracting(RebrickableSet::setNumber).containsExactly("10295-1");
	}

	@Test
	void searchWithoutResultListIsUnusable() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/?search=porsche&page_size=20"))
				.andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> gateway.searchSets("porsche")).isInstanceOf(UnusableExternalDataException.class);
	}

	@Test
	void failingSearchBecomesExternalApiException() {
		server.expect(requestTo("https://rebrickable.test/api/v3/lego/sets/?search=porsche&page_size=20"))
				.andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

		assertThatThrownBy(() -> gateway.searchSets("porsche")).isInstanceOf(ExternalApiException.class);
	}
}

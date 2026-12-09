package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.LegoSetPageResponse;
import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.dto.PartResponse;
import vives.be.Eindproject.java.backend.dto.SetSearchRequest;
import vives.be.Eindproject.java.backend.exception.ExternalApiException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.service.LegoSetService;
import vives.be.Eindproject.java.backend.service.ReviewService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LegoSetController.class)
class LegoSetControllerTest extends ControllerTestSupport {

	private static final LegoSetResponse SET = new LegoSetResponse("10295-1", "Porsche 911", 2021, 1458, null);

	private static final SetSearchRequest NO_FILTERS =
			new SetSearchRequest(null, null, null, null, null, null, null);

	@MockitoBean
	private LegoSetService legoSetService;

	@MockitoBean
	private ReviewService reviewService;

	@Test
	void partsOfASetArePublic() throws Exception {
		when(legoSetService.findParts("10295-1")).thenReturn(List.of(
				new PartResponse("3001", "Brick 2 x 4", null, "Red", "C91A09", 6)));

		mockMvc.perform(get("/api/sets/10295-1/parts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Brick 2 x 4"))
				.andExpect(jsonPath("$[0].quantity").value(6));
	}

	@Test
	void partsOfAnUnknownSetGiveNotFound() throws Exception {
		when(legoSetService.findParts("404-1")).thenThrow(new ResourceNotFoundException("Set", "404-1"));

		mockMvc.perform(get("/api/sets/404-1/parts")).andExpect(status().isNotFound());
	}

	@Test
	void partsWithAnInvalidSetNumberAreRejected() throws Exception {
		mockMvc.perform(get("/api/sets/-bad/parts")).andExpect(status().isBadRequest());
		verifyNoInteractions(legoSetService);
	}

	@Test
	void allSetsAreListedWithDefaultPaging() throws Exception {
		when(legoSetService.findAll(NO_FILTERS, 1, 20))
				.thenReturn(new LegoSetPageResponse(List.of(SET), 1, 20, 45, 3));

		mockMvc.perform(get("/api/sets").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sets[0].setNumber").value("10295-1"))
				.andExpect(jsonPath("$.totalElements").value(45))
				.andExpect(jsonPath("$.totalPages").value(3));
	}

	@Test
	void searchAndPagingParametersArePassedOn() throws Exception {
		when(legoSetService.findAll(new SetSearchRequest("porsche", null, null, null, null, null, null), 2, 50))
				.thenReturn(new LegoSetPageResponse(List.of(SET), 2, 50, 51, 2));

		mockMvc.perform(get("/api/sets?search=porsche&page=2&size=50").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(2));
	}

	@Test
	void filtersAndSortOrderArePassedOn() throws Exception {
		SetSearchRequest filters = new SetSearchRequest(null, 158, 2000, 2020, 10, 500, "-year");
		when(legoSetService.findAll(filters, 1, 20))
				.thenReturn(new LegoSetPageResponse(List.of(SET), 1, 20, 1, 1));

		mockMvc.perform(get("/api/sets?themeId=158&minYear=2000&maxYear=2020&minParts=10&maxParts=500&sort=-year"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sets[0].setNumber").value("10295-1"));
	}

	@Test
	void invalidFiltersAreRejected() throws Exception {
		mockMvc.perform(get("/api/sets?minYear=1900&sort=price&minParts=-1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.minYear").exists())
				.andExpect(jsonPath("$.errors.minParts").exists())
				.andExpect(jsonPath("$.errors.sort").exists());
		mockMvc.perform(get("/api/sets?minYear=2020&maxYear=2000"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.yearRangeValid").exists());
		verifyNoInteractions(legoSetService);
	}

	@Test
	void searchTermOfOneCharacterIsRejected() throws Exception {
		mockMvc.perform(get("/api/sets").param("search", "p").with(asUser()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.search").exists());
		verifyNoInteractions(legoSetService);
	}

	@Test
	void pageAndSizeOutsideTheLimitsAreRejected() throws Exception {
		mockMvc.perform(get("/api/sets?page=0&size=101").with(asUser()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.page").exists())
				.andExpect(jsonPath("$.errors.size").exists());
		verifyNoInteractions(legoSetService);
	}

	@Test
	void pageBeyondTheLastOneGivesNotFound() throws Exception {
		when(legoSetService.findAll(NO_FILTERS, 999, 20)).thenThrow(new ResourceNotFoundException("Page", 999));

		mockMvc.perform(get("/api/sets?page=999").with(asUser()))
				.andExpect(status().isNotFound());
	}

	@Test
	void failureOfRebrickableGivesBadGateway() throws Exception {
		when(legoSetService.findAll(NO_FILTERS, 1, 20)).thenThrow(new ExternalApiException("down", null));

		mockMvc.perform(get("/api/sets").with(asUser()))
				.andExpect(status().isBadGateway());
	}

	@Test
	void adminMayAlsoReadSets() throws Exception {
		when(legoSetService.findBySetNumber("10295-1")).thenReturn(SET);

		mockMvc.perform(get("/api/sets/10295-1").with(asAdmin()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Porsche 911"));
	}

	@Test
	void unknownSetGivesNotFound() throws Exception {
		when(legoSetService.findBySetNumber("0-1")).thenThrow(new ResourceNotFoundException("Set", "0-1"));

		mockMvc.perform(get("/api/sets/0-1").with(asUser()))
				.andExpect(status().isNotFound());
	}

	@Test
	void invalidSetNumberIsRejected() throws Exception {
		mockMvc.perform(get("/api/sets/-bad").with(asUser()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.setNumber").exists());
	}

	@Test
	void reviewsOfASetAreListed() throws Exception {
		when(reviewService.findAllBySetNumber("10295-1")).thenReturn(List.of());

		mockMvc.perform(get("/api/sets/10295-1/reviews").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void visitorsWithoutTokenCanListSets() throws Exception {
		when(legoSetService.findAll(NO_FILTERS, 1, 20))
				.thenReturn(new LegoSetPageResponse(List.of(SET), 1, 20, 1, 1));

		mockMvc.perform(get("/api/sets"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sets[0].setNumber").value("10295-1"));
	}

	@Test
	void visitorsWithoutTokenCanReadASetAndItsReviews() throws Exception {
		when(legoSetService.findBySetNumber("10295-1")).thenReturn(SET);
		when(reviewService.findAllBySetNumber("10295-1")).thenReturn(List.of());

		mockMvc.perform(get("/api/sets/10295-1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Porsche 911"));
		mockMvc.perform(get("/api/sets/10295-1/reviews"))
				.andExpect(status().isOk());
	}
}

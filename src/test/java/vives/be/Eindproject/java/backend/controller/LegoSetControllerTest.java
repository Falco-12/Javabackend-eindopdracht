package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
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

	@MockitoBean
	private LegoSetService legoSetService;

	@MockitoBean
	private ReviewService reviewService;

	@Test
	void searchReturnsMatchingSets() throws Exception {
		when(legoSetService.search("porsche")).thenReturn(List.of(SET));

		mockMvc.perform(get("/api/sets").param("search", "porsche").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].setNumber").value("10295-1"));
	}

	@Test
	void searchTermOfOneCharacterIsRejected() throws Exception {
		mockMvc.perform(get("/api/sets").param("search", "p").with(asUser()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.search").exists());
		verifyNoInteractions(legoSetService);
	}

	@Test
	void searchWithoutTermIsRejected() throws Exception {
		mockMvc.perform(get("/api/sets").with(asUser()))
				.andExpect(status().isBadRequest());
	}

	@Test
	void searchFailureOfRebrickableGivesBadGateway() throws Exception {
		when(legoSetService.search("porsche")).thenThrow(new ExternalApiException("down", null));

		mockMvc.perform(get("/api/sets").param("search", "porsche").with(asUser()))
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
	void setsRequireAToken() throws Exception {
		mockMvc.perform(get("/api/sets/10295-1"))
				.andExpect(status().isUnauthorized());
	}
}

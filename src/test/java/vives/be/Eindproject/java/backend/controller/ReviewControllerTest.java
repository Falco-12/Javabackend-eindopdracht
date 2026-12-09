package vives.be.Eindproject.java.backend.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.dto.ReviewResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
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

@WebMvcTest(ReviewController.class)
class ReviewControllerTest extends ControllerTestSupport {

	private static final LegoSetResponse SET = new LegoSetResponse("10295-1", "Porsche 911", 2021, 1458, null);

	private static final ReviewResponse RESPONSE = new ReviewResponse(4L, "user", SET, 5, "Great", LocalDateTime.of(2026, 1, 1, 12, 0));

	private static final String BODY = """
			{"setNumber":"10295-1","rating":5}
			""";

	@MockitoBean
	private ReviewService service;

	@Test
	void listReturnsOwnEntries() throws Exception {
		when(service.findAll(USER_ID)).thenReturn(List.of(RESPONSE));

		mockMvc.perform(get("/api/reviews").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].set.setNumber").value("10295-1"));
	}

	@Test
	void getReturnsOneEntry() throws Exception {
		when(service.findById(USER_ID, 4L)).thenReturn(RESPONSE);

		mockMvc.perform(get("/api/reviews/4").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(4));
	}

	@Test
	void unknownEntryGivesNotFound() throws Exception {
		when(service.findById(USER_ID, 9L)).thenThrow(new ResourceNotFoundException("Entry", 9L));

		mockMvc.perform(get("/api/reviews/9").with(asUser()))
				.andExpect(status().isNotFound());
	}

	@Test
	void createReturnsCreatedWithLocation() throws Exception {
		when(service.create(any(), any())).thenReturn(RESPONSE);

		mockMvc.perform(post("/api/reviews").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/reviews/4"));
	}

	@Test
	void duplicateSetGivesConflict() throws Exception {
		when(service.create(any(), any())).thenThrow(new ConflictException("duplicate"));

		mockMvc.perform(post("/api/reviews").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("duplicate"));
	}

	@Test
	void invalidValueIsReported() throws Exception {
		mockMvc.perform(post("/api/reviews").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"setNumber":"10295-1","rating":6}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.rating").exists());
		verifyNoInteractions(service);
	}

	@Test
	void updateReturnsTheEntry() throws Exception {
		when(service.update(any(), any(), any())).thenReturn(RESPONSE);

		mockMvc.perform(put("/api/reviews/4").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isOk());
	}

	@Test
	void deleteReturnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/reviews/4").with(asUser()))
				.andExpect(status().isNoContent());
		verify(service).delete(USER_ID, 4L);
	}

	@Test
	void adminMayNotUseThisEndpoint() throws Exception {
		mockMvc.perform(get("/api/reviews").with(asAdmin()))
				.andExpect(status().isForbidden());
	}
}

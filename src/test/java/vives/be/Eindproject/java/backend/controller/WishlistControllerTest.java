package vives.be.Eindproject.java.backend.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.dto.WishlistResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.service.WishlistService;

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

@WebMvcTest(WishlistController.class)
class WishlistControllerTest extends ControllerTestSupport {

	private static final LegoSetResponse SET = new LegoSetResponse("10295-1", "Porsche 911", 2021, 1458, null);

	private static final WishlistResponse RESPONSE = new WishlistResponse(4L, SET, 1, LocalDateTime.of(2026, 1, 1, 12, 0));

	private static final String BODY = """
			{"setNumber":"10295-1","priority":1}
			""";

	@MockitoBean
	private WishlistService service;

	@Test
	void listReturnsOwnEntries() throws Exception {
		when(service.findAll(USER_ID)).thenReturn(List.of(RESPONSE));

		mockMvc.perform(get("/api/wishlist").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].set.setNumber").value("10295-1"));
	}

	@Test
	void getReturnsOneEntry() throws Exception {
		when(service.findById(USER_ID, 4L)).thenReturn(RESPONSE);

		mockMvc.perform(get("/api/wishlist/4").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(4));
	}

	@Test
	void unknownEntryGivesNotFound() throws Exception {
		when(service.findById(USER_ID, 9L)).thenThrow(new ResourceNotFoundException("Entry", 9L));

		mockMvc.perform(get("/api/wishlist/9").with(asUser()))
				.andExpect(status().isNotFound());
	}

	@Test
	void createReturnsCreatedWithLocation() throws Exception {
		when(service.create(any(), any())).thenReturn(RESPONSE);

		mockMvc.perform(post("/api/wishlist").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/wishlist/4"));
	}

	@Test
	void duplicateSetGivesConflict() throws Exception {
		when(service.create(any(), any())).thenThrow(new ConflictException("duplicate"));

		mockMvc.perform(post("/api/wishlist").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("duplicate"));
	}

	@Test
	void invalidValueIsReported() throws Exception {
		mockMvc.perform(post("/api/wishlist").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"setNumber":"10295-1","priority":0}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.priority").exists());
		verifyNoInteractions(service);
	}

	@Test
	void updateReturnsTheEntry() throws Exception {
		when(service.update(any(), any(), any())).thenReturn(RESPONSE);

		mockMvc.perform(put("/api/wishlist/4").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isOk());
	}

	@Test
	void deleteReturnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/wishlist/4").with(asUser()))
				.andExpect(status().isNoContent());
		verify(service).delete(USER_ID, 4L);
	}

	@Test
	void adminMayNotUseThisEndpoint() throws Exception {
		mockMvc.perform(get("/api/wishlist").with(asAdmin()))
				.andExpect(status().isForbidden());
	}
}

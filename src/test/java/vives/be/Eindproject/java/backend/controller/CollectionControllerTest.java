package vives.be.Eindproject.java.backend.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.CollectionRequest;
import vives.be.Eindproject.java.backend.dto.CollectionResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.service.CollectionService;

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

@WebMvcTest(CollectionController.class)
class CollectionControllerTest extends ControllerTestSupport {

	private static final CollectionResponse STAR_WARS =
			new CollectionResponse(1L, "Star Wars", "Space", false, LocalDateTime.of(2026, 1, 1, 12, 0));

	@MockitoBean
	private CollectionService collectionService;

	@Test
	void listReturnsTheCollectionsOfTheLoggedInUser() throws Exception {
		when(collectionService.findAll(USER_ID, null)).thenReturn(List.of(STAR_WARS));

		mockMvc.perform(get("/api/collections").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Star Wars"));
	}

	@Test
	void listPassesTheNameFilterToTheService() throws Exception {
		when(collectionService.findAll(USER_ID, "star")).thenReturn(List.of(STAR_WARS));

		mockMvc.perform(get("/api/collections").param("name", "star").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
	}

	@Test
	void tooLongNameFilterIsRejected() throws Exception {
		mockMvc.perform(get("/api/collections").param("name", "x".repeat(256)).with(asUser()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists());
	}

	@Test
	void getReturnsOneCollection() throws Exception {
		when(collectionService.findById(USER_ID, 1L)).thenReturn(STAR_WARS);

		mockMvc.perform(get("/api/collections/1").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.description").value("Space"));
	}

	@Test
	void unknownCollectionGivesNotFoundProblem() throws Exception {
		when(collectionService.findById(USER_ID, 99L))
				.thenThrow(new ResourceNotFoundException("Collection", 99L));

		mockMvc.perform(get("/api/collections/99").with(asUser()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Collection 99 was not found"));
	}

	@Test
	void nonNumericIdIsRejected() throws Exception {
		mockMvc.perform(get("/api/collections/abc").with(asUser()))
				.andExpect(status().isBadRequest());
	}

	@Test
	void createReturnsCreatedWithLocation() throws Exception {
		when(collectionService.create(USER_ID, new CollectionRequest("Star Wars", "Space"))).thenReturn(STAR_WARS);

		mockMvc.perform(post("/api/collections").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Star Wars","description":"Space"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/collections/1"))
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void createWithBlankNameListsTheInvalidField() throws Exception {
		mockMvc.perform(post("/api/collections").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"  "}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists());
		verifyNoInteractions(collectionService);
	}

	@Test
	void malformedJsonIsRejected() throws Exception {
		mockMvc.perform(post("/api/collections").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void updateReturnsTheChangedCollection() throws Exception {
		when(collectionService.update(USER_ID, 1L, new CollectionRequest("Star Wars", "Space"))).thenReturn(STAR_WARS);

		mockMvc.perform(put("/api/collections/1").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Star Wars","description":"Space"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Star Wars"));
	}

	@Test
	void deletingTheMainCollectionGivesConflict() throws Exception {
		doThrow(new ConflictException("The main collection cannot be deleted"))
				.when(collectionService).delete(USER_ID, 1L);

		mockMvc.perform(delete("/api/collections/1").with(asUser()))
				.andExpect(status().isConflict());
	}

	@Test
	void deleteReturnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/collections/1").with(asUser()))
				.andExpect(status().isNoContent());
		verify(collectionService).delete(USER_ID, 1L);
	}

	@Test
	void deletingAnUnknownCollectionGivesNotFound() throws Exception {
		doThrow(new ResourceNotFoundException("Collection", 99L)).when(collectionService).delete(USER_ID, 99L);

		mockMvc.perform(delete("/api/collections/99").with(asUser()))
				.andExpect(status().isNotFound());
	}

	@Test
	void requestWithoutTokenIsUnauthorized() throws Exception {
		mockMvc.perform(get("/api/collections"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void adminHasCollectionsToo() throws Exception {
		when(collectionService.findAll(USER_ID, null)).thenReturn(List.of(STAR_WARS));

		mockMvc.perform(get("/api/collections").with(asAdmin()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Star Wars"));
	}
}

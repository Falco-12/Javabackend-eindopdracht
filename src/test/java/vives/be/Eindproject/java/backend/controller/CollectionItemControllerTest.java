package vives.be.Eindproject.java.backend.controller;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.CollectionItemResponse;
import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.exception.ExternalApiException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.exception.UnusableExternalDataException;
import vives.be.Eindproject.java.backend.service.CollectionItemService;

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

@WebMvcTest(CollectionItemController.class)
class CollectionItemControllerTest extends ControllerTestSupport {

	private static final CollectionItemResponse ITEM = new CollectionItemResponse(
			3L, 1L, new LegoSetResponse("10295-1", "Porsche 911", 2021, 1458, null),
			new BigDecimal("149.99"), null, "New", null);

	private static final String BODY = """
			{"setNumber":"10295-1","purchasePrice":149.99,"condition":"New"}
			""";

	@MockitoBean
	private CollectionItemService itemService;

	@Test
	void listReturnsTheItems() throws Exception {
		when(itemService.findAll(USER_ID, 1L)).thenReturn(List.of(ITEM));

		mockMvc.perform(get("/api/collections/1/items").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].set.name").value("Porsche 911"));
	}

	@Test
	void getReturnsOneItem() throws Exception {
		when(itemService.findById(USER_ID, 1L, 3L)).thenReturn(ITEM);

		mockMvc.perform(get("/api/collections/1/items/3").with(asUser()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchasePrice").value(149.99));
	}

	@Test
	void itemOfUnknownCollectionGivesNotFound() throws Exception {
		when(itemService.findAll(USER_ID, 9L)).thenThrow(new ResourceNotFoundException("Collection", 9L));

		mockMvc.perform(get("/api/collections/9/items").with(asUser()))
				.andExpect(status().isNotFound());
	}

	@Test
	void createReturnsCreatedWithLocation() throws Exception {
		when(itemService.create(any(), any(), any())).thenReturn(ITEM);

		mockMvc.perform(post("/api/collections/1/items").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/collections/1/items/3"));
	}

	@Test
	void invalidFieldsAreAllReported() throws Exception {
		mockMvc.perform(post("/api/collections/1/items").with(asUser())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"setNumber":"../x","purchasePrice":-1,"purchaseDate":"2999-01-01"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.setNumber").exists())
				.andExpect(jsonPath("$.errors.purchasePrice").exists())
				.andExpect(jsonPath("$.errors.purchaseDate").exists());
		verifyNoInteractions(itemService);
	}

	@Test
	void setUnknownAtRebrickableGivesUnprocessableContent() throws Exception {
		when(itemService.create(any(), any(), any())).thenThrow(new UnusableExternalDataException("unknown"));

		mockMvc.perform(post("/api/collections/1/items").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().is(422));
	}

	@Test
	void unavailableRebrickableGivesBadGateway() throws Exception {
		when(itemService.create(any(), any(), any())).thenThrow(new ExternalApiException("down", null));

		mockMvc.perform(post("/api/collections/1/items").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isBadGateway());
	}

	@Test
	void updateReturnsTheItem() throws Exception {
		when(itemService.update(any(), any(), any(), any())).thenReturn(ITEM);

		mockMvc.perform(put("/api/collections/1/items/3").with(asUser())
				.contentType(MediaType.APPLICATION_JSON).content(BODY))
				.andExpect(status().isOk());
	}

	@Test
	void deleteReturnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/collections/1/items/3").with(asUser()))
				.andExpect(status().isNoContent());
		verify(itemService).delete(USER_ID, 1L, 3L);
	}
}

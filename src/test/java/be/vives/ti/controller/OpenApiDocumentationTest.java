package be.vives.ti.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Checks which status codes Swagger UI shows for every endpoint. */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void everyEndpointDocumentsItsStatusCodes() throws Exception {
		String json = mockMvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString();
		Map<String, Map<String, Map<String, Object>>> paths = JsonPath.read(json, "$.paths");

		Map<String, String> actual = new LinkedHashMap<>();
		paths.forEach((path, operations) -> operations.forEach((method, operation) -> {
			Map<?, ?> responses = (Map<?, ?>) operation.get("responses");
			actual.put(method.toUpperCase() + " " + path,
					responses.keySet().stream().map(Object::toString).sorted().collect(Collectors.joining(" ")));
		}));

		assertThat(actual).containsExactlyInAnyOrderEntriesOf(Map.ofEntries(
				Map.entry("POST /api/auth/register", "201 400 409"),
				Map.entry("POST /api/auth/login", "200 400 401"),
				Map.entry("GET /api/collections", "200 400 401"),
				Map.entry("POST /api/collections", "201 400 401"),
				Map.entry("GET /api/collections/{id}", "200 400 401 404"),
				Map.entry("PUT /api/collections/{id}", "200 400 401 404"),
				Map.entry("DELETE /api/collections/{id}", "204 400 401 404 409"),
				Map.entry("GET /api/collections/{collectionId}/items", "200 400 401 404"),
				Map.entry("POST /api/collections/{collectionId}/items", "201 400 401 404 422 502"),
				Map.entry("GET /api/collections/{collectionId}/items/{id}", "200 400 401 404"),
				Map.entry("PUT /api/collections/{collectionId}/items/{id}", "200 400 401 404 422 502"),
				Map.entry("DELETE /api/collections/{collectionId}/items/{id}", "204 400 401 404"),
				Map.entry("GET /api/sets", "200 400 404 502"),
				Map.entry("GET /api/sets/{setNumber}", "200 400 404 502"),
				Map.entry("GET /api/sets/{setNumber}/parts", "200 400 404 502"),
				Map.entry("GET /api/sets/{setNumber}/reviews", "200 400"),
				Map.entry("GET /api/themes", "200 502"),
				Map.entry("GET /api/reviews", "200 401"),
				Map.entry("POST /api/reviews", "201 400 401 409 422 502"),
				Map.entry("GET /api/reviews/{id}", "200 400 401 404"),
				Map.entry("PUT /api/reviews/{id}", "200 400 401 404 409 422 502"),
				Map.entry("DELETE /api/reviews/{id}", "204 400 401 404"),
				Map.entry("GET /api/wishlist", "200 401"),
				Map.entry("POST /api/wishlist", "201 400 401 409 422 502"),
				Map.entry("GET /api/wishlist/{id}", "200 400 401 404"),
				Map.entry("PUT /api/wishlist/{id}", "200 400 401 404 409 422 502"),
				Map.entry("DELETE /api/wishlist/{id}", "204 400 401 404"),
				Map.entry("GET /api/users", "200 401 403"),
				Map.entry("GET /api/users/me", "200 401 404"),
				Map.entry("PUT /api/users/{id}/admin", "200 400 401 403 404 409"),
				Map.entry("DELETE /api/users/{id}", "204 400 401 403 404 409"),
				Map.entry("DELETE /api/admin/reviews/{id}", "204 400 401 403 404")));
	}
}

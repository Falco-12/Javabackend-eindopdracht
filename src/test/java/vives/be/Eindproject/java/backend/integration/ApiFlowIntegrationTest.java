package vives.be.Eindproject.java.backend.integration;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import vives.be.Eindproject.java.backend.client.RebrickableGateway;
import vives.be.Eindproject.java.backend.client.RebrickableSet;
import vives.be.Eindproject.java.backend.repository.CollectionItemRepository;
import vives.be.Eindproject.java.backend.repository.LegoSetRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs all layers together, with real transactions and only Rebrickable replaced.
 * It has its own database because it does not roll back.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:apiflow")
@AutoConfigureMockMvc
class ApiFlowIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CollectionItemRepository items;

	@Autowired
	private LegoSetRepository sets;

	@MockitoBean
	private RebrickableGateway rebrickable;

	@BeforeEach
	void stubRebrickable() {
		when(rebrickable.findSet("10295-1"))
				.thenReturn(Optional.of(new RebrickableSet("10295-1", "Porsche 911", 2021, 1458, null)));
		when(rebrickable.findSet("404-1")).thenReturn(Optional.empty());
	}

	@Test
	void everyNewUserStartsWithAMainCollectionThatCannotBeDeleted() throws Exception {
		String user = registerAndLogin("starter");

		send(user, get("/api/collections"), null).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].main").value(true));
		int mainId = JsonPath.read(send(user, get("/api/collections"), null)
				.andReturn().getResponse().getContentAsString(), "$[0].id");

		send(user, delete("/api/collections/" + mainId), null).andExpect(status().isConflict());
		send(user, get("/api/collections/" + mainId), null).andExpect(status().isOk());
	}

	@Test
	void theAdminHasAMainCollectionToo() throws Exception {
		String admin = login("admin", "Admin123!");

		send(admin, get("/api/collections"), null).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].main").value(true));
	}

	@Test
	void anAdminCanPromoteAUserWhoThenLogsInAsAdmin() throws Exception {
		String user = registerAndLogin("promotee");
		String admin = login("admin", "Admin123!");
		String userId = String.valueOf(JsonPath.<Integer>read(send(user, get("/api/users/me"), null)
				.andReturn().getResponse().getContentAsString(), "$.id"));

		send(user, put("/api/users/" + userId + "/admin"), null).andExpect(status().isForbidden());
		send(admin, put("/api/users/" + userId + "/admin"), null).andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));
		send(admin, put("/api/users/" + userId + "/admin"), null).andExpect(status().isConflict());

		// The role is in the token, so the new admin has to log in again.
		send(login("promotee", "correct-horse"), get("/api/users"), null).andExpect(status().isOk());
	}

	@Test
	void collectionItemsReviewsAndWishlistWorkEndToEnd() throws Exception {
		String owner = registerAndLogin("owner");
		String other = registerAndLogin("other");

		String collectionPath = "/api/collections/" + create(owner, "/api/collections", """
				{"name":"Cars"}
				""");
		String itemsPath = collectionPath + "/items";
		int itemId = create(owner, itemsPath, """
				{"setNumber":" 10295-1 ","purchasePrice":149.99}
				""");
		create(owner, itemsPath, """
				{"setNumber":"10295-1"}
				""");

		send(owner, get(itemsPath), null).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].set.name").value("Porsche 911"));
		send(owner, put(itemsPath + "/" + itemId), """
				{"setNumber":"10295-1","condition":"Used"}
				""").andExpect(status().isOk()).andExpect(jsonPath("$.condition").value("Used"));
		send(owner, post(itemsPath), """
				{"setNumber":"404-1"}
				""").andExpect(status().is(422));

		send(other, get(collectionPath), null).andExpect(status().isNotFound());
		send(other, get(itemsPath + "/" + itemId), null).andExpect(status().isNotFound());
		send(other, delete(collectionPath), null).andExpect(status().isNotFound());

		String review = """
				{"setNumber":"10295-1","rating":5,"comment":"Great build"}
				""";
		int reviewId = create(owner, "/api/reviews", review);
		send(owner, post("/api/reviews"), review).andExpect(status().isConflict());
		send(owner, put("/api/reviews/" + reviewId), """
				{"setNumber":"10295-1","rating":4}
				""").andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(4));
		send(other, get("/api/sets/10295-1/reviews"), null)
				.andExpect(jsonPath("$[0].username").value("owner"));

		String wish = """
				{"setNumber":"10295-1","priority":2}
				""";
		create(owner, "/api/wishlist", wish);
		send(owner, post("/api/wishlist"), wish).andExpect(status().isConflict());
		send(owner, get("/api/wishlist"), null).andExpect(jsonPath("$[0].set.setNumber").value("10295-1"));

		// The set was imported once and then reused from the database.
		verify(rebrickable, times(1)).findSet("10295-1");
		assertThat(sets.count()).isEqualTo(1);

		send(owner, delete(collectionPath), null).andExpect(status().isNoContent());
		assertThat(items.count()).isZero();

		String admin = login("admin", "Admin123!");
		String ownerId = String.valueOf(JsonPath.<Integer>read(send(owner, get("/api/users/me"), null)
				.andReturn().getResponse().getContentAsString(), "$.id"));
		send(admin, delete("/api/users/" + ownerId), null).andExpect(status().isNoContent());
		send(other, get("/api/sets/10295-1/reviews"), null).andExpect(jsonPath("$.length()").value(0));
	}

	private String registerAndLogin(String username) throws Exception {
		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"%s","email":"%s@example.com","password":"correct-horse"}
						""".formatted(username, username)))
				.andExpect(status().isCreated());
		return login(username, "correct-horse");
	}

	private String login(String username, String password) throws Exception {
		String body = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"%s","password":"%s"}
						""".formatted(username, password)))
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.token");
	}

	private int create(String token, String path, String json) throws Exception {
		var result = send(token, post(path), json).andExpect(status().isCreated()).andReturn();
		int id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
		assertThat(result.getResponse().getHeader("Location")).endsWith(path + "/" + id);
		return id;
	}

	private org.springframework.test.web.servlet.ResultActions send(
			String token, MockHttpServletRequestBuilder request, String json) throws Exception {
		request.header("Authorization", "Bearer " + token);
		if (json != null) {
			request.contentType(MediaType.APPLICATION_JSON).content(json);
		}
		return mockMvc.perform(request);
	}
}

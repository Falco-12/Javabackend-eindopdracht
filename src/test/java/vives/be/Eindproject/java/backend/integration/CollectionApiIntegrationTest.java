package vives.be.Eindproject.java.backend.integration;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import vives.be.Eindproject.java.backend.model.Collection;
import vives.be.Eindproject.java.backend.model.CollectionItem;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.repository.CollectionItemRepository;
import vives.be.Eindproject.java.backend.repository.CollectionRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CollectionApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CollectionRepository collectionRepository;

	@Autowired
	private CollectionItemRepository collectionItemRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private Long userId;

	@BeforeEach
	void setUp() {
		String suffix = UUID.randomUUID().toString();
		User user = userRepository.saveAndFlush(
				new User("user-" + suffix, suffix + "@example.com", "test-password"));
		userId = user.getId();
	}

	@Test
	void createAndRetrieveCollection() throws Exception {
		var createResult = mockMvc.perform(post("/api/users/{userId}/collections", userId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Star Wars","description":"Space sets"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.name").value("Star Wars"))
				.andExpect(jsonPath("$.userId").value(userId))
				.andReturn();

		Integer collectionId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");
		assertTrue(createResult.getResponse().getHeader("Location")
				.endsWith("/api/users/" + userId + "/collections/" + collectionId));

		mockMvc.perform(get("/api/users/{userId}/collections/{id}", userId, collectionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.description").value("Space sets"));

		mockMvc.perform(get("/api/users/{userId}/collections", userId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Star Wars"));
	}

	@Test
	void collectionIsOwnerScopedAndCannotBeDeletedWithItems() throws Exception {
		var createResult = mockMvc.perform(post("/api/users/{userId}/collections", userId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Technic"}
						"""))
				.andExpect(status().isCreated())
				.andReturn();

		Integer collectionId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");
		String otherUserId = userRepository.saveAndFlush(
				new User("other-" + UUID.randomUUID(), UUID.randomUUID() + "@example.com", "test-password"))
				.getId()
				.toString();

		mockMvc.perform(get("/api/users/{userId}/collections/{id}", otherUserId, collectionId))
				.andExpect(status().isNotFound());

		collectionItemRepository.saveAndFlush(
				new CollectionItem(collectionId.longValue(), "10295-1", null, null, null, null));

		mockMvc.perform(delete("/api/users/{userId}/collections/{id}", userId, collectionId))
				.andExpect(status().isConflict());
	}

	@Test
	void invalidCollectionNameIsRejected() throws Exception {
		mockMvc.perform(post("/api/users/{userId}/collections", userId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"  "}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void collectionItemsCanBeManagedOnlyWithinTheirCollection() throws Exception {
		var collection = collectionRepository.saveAndFlush(
				new Collection("Technic", null, userId));
		long collectionId = collection.getId();
		String itemsPath = "/api/users/" + userId + "/collections/" + collectionId + "/items";

		var createResult = mockMvc.perform(post(itemsPath)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":" 42141-1 ","purchasePrice":49.99,"purchaseDate":"2022-01-01","condition":"New","notes":"Complete"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.brickLinkSetId").value("42141-1"))
				.andExpect(jsonPath("$.collectionId").value(collectionId))
				.andReturn();

		Integer itemId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");
		assertTrue(createResult.getResponse().getHeader("Location").endsWith(itemsPath + "/" + itemId));

		mockMvc.perform(get(itemsPath + "/{id}", itemId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchasePrice").value(49.99));

		mockMvc.perform(put(itemsPath + "/{id}", itemId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":"42141-1","purchasePrice":39.99,"condition":"Used"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchasePrice").value(39.99))
				.andExpect(jsonPath("$.condition").value("Used"));

		mockMvc.perform(delete(itemsPath + "/{id}", itemId))
				.andExpect(status().isNoContent());
		mockMvc.perform(get(itemsPath + "/{id}", itemId))
				.andExpect(status().isNotFound());
	}

	@Test
	void collectionItemRejectsNegativePurchasePrice() throws Exception {
		var collection = collectionRepository.saveAndFlush(
				new Collection("Technic", null, userId));

		mockMvc.perform(post("/api/users/{userId}/collections/{collectionId}/items", userId, collection.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":"42141-1","purchasePrice":-1}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void reviewCanBeCreatedUpdatedAndDeletedByItsUser() throws Exception {
		var createResult = mockMvc.perform(post("/api/users/{userId}/reviews", userId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":"42141-1","rating":5,"comment":"Great build"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.rating").value(5))
				.andExpect(jsonPath("$.userId").value(userId))
				.andReturn();

		Integer reviewId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");
		mockMvc.perform(put("/api/users/{userId}/reviews/{id}", userId, reviewId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":"42141-1","rating":4,"comment":"Still good"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.rating").value(4));

		mockMvc.perform(delete("/api/users/{userId}/reviews/{id}", userId, reviewId))
				.andExpect(status().isNoContent());
	}

	@Test
	void wishlistCanBeCreatedAndPrioritized() throws Exception {
		var createResult = mockMvc.perform(post("/api/users/{userId}/wishlist", userId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":"42141-1","priority":3}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.priority").value(3))
				.andReturn();

		Integer itemId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");
		mockMvc.perform(put("/api/users/{userId}/wishlist/{id}", userId, itemId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"brickLinkSetId":"42141-1","priority":1}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.priority").value(1));

		mockMvc.perform(get("/api/users/{userId}/wishlist", userId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].brickLinkSetId").value("42141-1"));

		mockMvc.perform(delete("/api/users/{userId}/wishlist/{id}", userId, itemId))
				.andExpect(status().isNoContent());
	}

	@Test
	void userRegistrationHashesPasswordAndDoesNotReturnIt() throws Exception {
		String username = "registered-" + UUID.randomUUID();
		String password = "correct-horse-battery";

		var createResult = mockMvc.perform(post("/api/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"%s","email":"%s@example.com","password":"%s"}
						""".formatted(username, username, password)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.username").value(username))
				.andExpect(jsonPath("$.password").doesNotExist());

		User savedUser = userRepository.findByUsername(username).orElseThrow();
		assertTrue(passwordEncoder.matches(password, savedUser.getPassword()));

		mockMvc.perform(get("/api/users/{id}", savedUser.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(username + "@example.com"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void userRegistrationRejectsDuplicateUsername() throws Exception {
		String username = "duplicate-" + UUID.randomUUID();
		String body = """
				{"username":"%s","email":"%s@example.com","password":"correct-horse-battery"}
				""".formatted(username, username);

		mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isConflict());
	}
}

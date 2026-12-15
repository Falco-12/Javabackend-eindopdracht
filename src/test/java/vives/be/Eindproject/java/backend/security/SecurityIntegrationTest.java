package vives.be.Eindproject.java.backend.security;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import vives.be.Eindproject.java.backend.model.Role;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Uses real tokens, so signature, expiry and role claims are all checked. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JwtEncoder jwtEncoder;

	@Test
	void bothDefaultUsersCanLogInAndHaveTheirRole() throws Exception {
		mockMvc.perform(get("/api/users/me").header("Authorization", login("admin", "Admin123!")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"));
		mockMvc.perform(get("/api/users/me").header("Authorization", login("user", "User123!")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	void wrongPasswordAndUnknownUserAreUnauthorized() throws Exception {
		for (String username : List.of("admin", "nobody")) {
			mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
					.content("""
							{"username":"%s","password":"wrong-password"}
							""".formatted(username)))
					.andExpect(status().isUnauthorized());
		}
	}

	@Test
	void registrationCannotGrantTheAdminRole() throws Exception {
		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"mallory","email":"mallory@example.com","password":"correct-horse","role":"ADMIN"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist());

		User saved = userRepository.findByUsername("mallory").orElseThrow();
		assertThat(saved.getRole()).isEqualTo(Role.USER);
		assertThat(saved.getPassword()).startsWith("$2").doesNotContain("correct-horse");
	}

	@Test
	void missingTokenIsUnauthorizedProblem() throws Exception {
		mockMvc.perform(get("/api/users/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void garbageTokenIsUnauthorized() throws Exception {
		mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer not-a-token"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void tamperedSignatureIsUnauthorized() throws Exception {
		String token = login("user", "User123!");
		int signature = token.lastIndexOf('.') + 1;
		char replacement = token.charAt(signature) == 'A' ? 'B' : 'A';
		String tampered = token.substring(0, signature) + replacement + token.substring(signature + 1);

		mockMvc.perform(get("/api/users/me").header("Authorization", tampered))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void expiredTokenIsUnauthorized() throws Exception {
		User user = userRepository.findByUsername("user").orElseThrow();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(TokenService.ISSUER)
				.subject(String.valueOf(user.getId()))
				.issuedAt(Instant.now().minusSeconds(7200))
				.expiresAt(Instant.now().minusSeconds(3600))
				.claim("roles", List.of("USER"))
				.build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

		mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void rolesAreEnforcedWithRealTokens() throws Exception {
		mockMvc.perform(get("/api/users").header("Authorization", login("user", "User123!")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403));
		mockMvc.perform(get("/api/users").header("Authorization", login("admin", "Admin123!")))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/wishlist").header("Authorization", login("admin", "Admin123!")))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/reviews").header("Authorization", login("admin", "Admin123!")))
				.andExpect(status().isForbidden());
	}

	@Test
	void tokenOfADeletedUserIsRejected() throws Exception {
		String userToken = login("user", "User123!");
		Long userId = userRepository.findByUsername("user").orElseThrow().getId();

		mockMvc.perform(delete("/api/users/" + userId).header("Authorization", login("admin", "Admin123!")))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/users/me").header("Authorization", userToken))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void apiDocumentationIsPublicAndDeclaresBearerSecurity() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
				.andExpect(jsonPath("$.paths['/api/collections'].post.responses['201']").exists());
	}

	@Test
	void onlyTheWebAppOriginMayCallTheApiFromABrowser() throws Exception {
		mockMvc.perform(options("/api/users/me")
				.header("Origin", "http://localhost:8081")
				.header("Access-Control-Request-Method", "GET")
				.header("Access-Control-Request-Headers", "Authorization"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:8081"));
		mockMvc.perform(options("/api/users/me")
				.header("Origin", "http://evil.example.com")
				.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isForbidden());
	}

	private String login(String username, String password) throws Exception {
		String body = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"%s","password":"%s"}
						""".formatted(username, password)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		return "Bearer " + JsonPath.<String>read(body, "$.token");
	}
}

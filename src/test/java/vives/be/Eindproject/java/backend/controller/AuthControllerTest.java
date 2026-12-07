package vives.be.Eindproject.java.backend.controller;

import java.time.Instant;

import org.springframework.security.authentication.BadCredentialsException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vives.be.Eindproject.java.backend.dto.LoginRequest;
import vives.be.Eindproject.java.backend.dto.RegisterRequest;
import vives.be.Eindproject.java.backend.dto.TokenResponse;
import vives.be.Eindproject.java.backend.dto.UserResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.model.Role;
import vives.be.Eindproject.java.backend.service.AuthService;
import vives.be.Eindproject.java.backend.service.UserService;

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

@WebMvcTest(AuthController.class)
class AuthControllerTest extends ControllerTestSupport {

	private static final String REGISTRATION = """
			{"username":"falco","email":"falco@example.com","password":"correct-horse"}
			""";

	@MockitoBean
	private AuthService authService;

	@MockitoBean
	private UserService userService;

	@Test
	void registerReturnsCreatedWithoutNeedingAToken() throws Exception {
		when(userService.register(new RegisterRequest("falco", "falco@example.com", "correct-horse")))
				.thenReturn(new UserResponse(1L, "falco", "falco@example.com", Role.USER));

		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/users/me"))
				.andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	void registerWithInvalidFieldsListsThem() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"","email":"nope","password":"short"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.username").exists())
				.andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.password").exists());
		verifyNoInteractions(userService);
	}

	@Test
	void passwordLongerThan72BytesIsRejected() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"falco","email":"falco@example.com","password":"%s"}
						""".formatted("é".repeat(40))))
				.andExpect(status().isBadRequest());
		verifyNoInteractions(userService);
	}

	@Test
	void duplicateRegistrationGivesConflict() throws Exception {
		when(userService.register(any())).thenThrow(new ConflictException("exists"));

		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
				.andExpect(status().isConflict());
	}

	@Test
	void loginReturnsAToken() throws Exception {
		when(authService.login(new LoginRequest("falco", "correct-horse")))
				.thenReturn(new TokenResponse("abc", "Bearer", Instant.parse("2026-01-01T12:00:00Z")));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"falco","password":"correct-horse"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("abc"));
	}

	@Test
	void failedLoginIsUnauthorized() throws Exception {
		when(authService.login(any())).thenThrow(new BadCredentialsException("Invalid username or password"));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"falco","password":"wrong"}
						"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value("Invalid username or password"));
	}

	@Test
	void loginWithoutPasswordIsRejected() throws Exception {
		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"username":"falco"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.password").exists());
	}
}

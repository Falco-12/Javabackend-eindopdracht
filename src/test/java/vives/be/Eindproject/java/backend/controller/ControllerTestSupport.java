package vives.be.Eindproject.java.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import vives.be.Eindproject.java.backend.config.SecurityConfig;
import vives.be.Eindproject.java.backend.repository.UserRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/** Shared setup for the web slice tests: the real security rules with a simulated token. */
@Import(SecurityConfig.class)
abstract class ControllerTestSupport {

	static final long USER_ID = 7L;

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	UserRepository userRepository;

	static RequestPostProcessor asUser() {
		return withRole("USER");
	}

	static RequestPostProcessor asAdmin() {
		return withRole("ADMIN");
	}

	private static RequestPostProcessor withRole(String role) {
		return jwt()
				.jwt(token -> token.subject(String.valueOf(USER_ID)))
				.authorities(new SimpleGrantedAuthority("ROLE_" + role));
	}
}

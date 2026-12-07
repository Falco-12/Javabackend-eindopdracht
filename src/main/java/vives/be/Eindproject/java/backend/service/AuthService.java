package vives.be.Eindproject.java.backend.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.LoginRequest;
import vives.be.Eindproject.java.backend.dto.TokenResponse;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.repository.UserRepository;
import vives.be.Eindproject.java.backend.security.TokenService;

@Service
@Transactional(readOnly = true)
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	public TokenResponse login(LoginRequest request) {
		User user = userRepository.findByUsername(request.username().trim())
				.filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPassword()))
				.orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
		return tokenService.issue(user);
	}
}

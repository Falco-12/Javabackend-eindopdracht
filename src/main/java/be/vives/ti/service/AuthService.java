package be.vives.ti.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.dto.LoginRequest;
import be.vives.ti.dto.TokenResponse;
import be.vives.ti.model.User;
import be.vives.ti.dao.UserRepository;
import be.vives.ti.security.TokenService;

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

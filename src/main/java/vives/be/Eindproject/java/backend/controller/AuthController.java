package vives.be.Eindproject.java.backend.controller;

import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import vives.be.Eindproject.java.backend.dto.LoginRequest;
import vives.be.Eindproject.java.backend.dto.RegisterRequest;
import vives.be.Eindproject.java.backend.dto.TokenResponse;
import vives.be.Eindproject.java.backend.dto.UserResponse;
import vives.be.Eindproject.java.backend.service.AuthService;
import vives.be.Eindproject.java.backend.service.UserService;

@RestController
@RequestMapping("/api/auth")
@SecurityRequirements
public class AuthController {

	private final AuthService authService;
	private final UserService userService;

	public AuthController(AuthService authService, UserService userService) {
		this.authService = authService;
		this.userService = userService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Public: register a new account with the USER role")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
		UserResponse created = userService.register(request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentContextPath()
				.path("/api/users/me")
				.build()
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PostMapping("/login")
	@Operation(summary = "Public: log in and receive a JWT")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}
}

package be.vives.ti.controller;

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

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.LoginRequest;
import be.vives.ti.dto.RegisterRequest;
import be.vives.ti.dto.TokenResponse;
import be.vives.ti.dto.UserResponse;
import be.vives.ti.service.AuthService;
import be.vives.ti.service.UserService;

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
	@ApiErrors.BadRequest
	@ApiErrors.Conflict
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
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@Operation(summary = "Public: log in and receive a JWT")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}
}

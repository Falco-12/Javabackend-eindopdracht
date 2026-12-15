package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import vives.be.Eindproject.java.backend.dto.UserResponse;
import vives.be.Eindproject.java.backend.security.CurrentUserId;
import vives.be.Eindproject.java.backend.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	@Operation(summary = "USER, ADMIN: your own account")
	public ResponseEntity<UserResponse> getCurrentUser(@CurrentUserId Long userId) {
		return ResponseEntity.ok(userService.findById(userId));
	}

	@GetMapping
	@Operation(summary = "ADMIN: list all users")
	public ResponseEntity<List<UserResponse>> getUsers() {
		return ResponseEntity.ok(userService.findAll());
	}

	@PutMapping("/{id}/admin")
	@Operation(summary = "ADMIN: give a user the ADMIN role")
	public ResponseEntity<UserResponse> makeAdmin(@PathVariable Long id) {
		return ResponseEntity.ok(userService.promote(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "ADMIN: delete a user and all their data")
	public ResponseEntity<Void> deleteUser(@CurrentUserId Long userId, @PathVariable Long id) {
		userService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

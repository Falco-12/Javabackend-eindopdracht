package be.vives.ti.controller;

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

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.UserResponse;
import be.vives.ti.security.CurrentUserId;
import be.vives.ti.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER, ADMIN: your own account")
	public ResponseEntity<UserResponse> getCurrentUser(@CurrentUserId Long userId) {
		return ResponseEntity.ok(userService.findById(userId));
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.Unauthorized
	@ApiErrors.Forbidden
	@Operation(summary = "ADMIN: list all users")
	public ResponseEntity<List<UserResponse>> getUsers() {
		return ResponseEntity.ok(userService.findAll());
	}

	@PutMapping("/{id}/admin")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.Forbidden
	@ApiErrors.NotFound
	@ApiErrors.Conflict
	@Operation(summary = "ADMIN: give a user the ADMIN role")
	public ResponseEntity<UserResponse> makeAdmin(@PathVariable Long id) {
		return ResponseEntity.ok(userService.promote(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.Forbidden
	@ApiErrors.NotFound
	@ApiErrors.Conflict
	@Operation(summary = "ADMIN: delete a user and all their data")
	public ResponseEntity<Void> deleteUser(@CurrentUserId Long userId, @PathVariable Long id) {
		userService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

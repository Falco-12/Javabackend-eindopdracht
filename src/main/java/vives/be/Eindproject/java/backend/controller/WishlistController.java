package vives.be.Eindproject.java.backend.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;

import vives.be.Eindproject.java.backend.dto.WishlistRequest;
import vives.be.Eindproject.java.backend.dto.WishlistResponse;
import vives.be.Eindproject.java.backend.security.CurrentUserId;
import vives.be.Eindproject.java.backend.service.WishlistService;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

	private final WishlistService wishlistService;

	public WishlistController(WishlistService wishlistService) {
		this.wishlistService = wishlistService;
	}

	@GetMapping
	@Operation(summary = "USER: list your wishlist items")
	public ResponseEntity<List<WishlistResponse>> getAll(@CurrentUserId Long userId) {
		return ResponseEntity.ok(wishlistService.findAll(userId));
	}

	@GetMapping("/{id}")
	@Operation(summary = "USER: one of your wishlist items")
	public ResponseEntity<WishlistResponse> getOne(@CurrentUserId Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(wishlistService.findById(userId, id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "USER: add a wishlist item")
	public ResponseEntity<WishlistResponse> create(@CurrentUserId Long userId, @Valid @RequestBody WishlistRequest request) {
		WishlistResponse created = wishlistService.create(userId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	@Operation(summary = "USER: update a wishlist item")
	public ResponseEntity<WishlistResponse> update(
			@CurrentUserId Long userId, @PathVariable Long id, @Valid @RequestBody WishlistRequest request) {
		return ResponseEntity.ok(wishlistService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "USER: delete a wishlist item")
	public ResponseEntity<Void> delete(@CurrentUserId Long userId, @PathVariable Long id) {
		wishlistService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

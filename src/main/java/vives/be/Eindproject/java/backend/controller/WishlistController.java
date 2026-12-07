package vives.be.Eindproject.java.backend.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import vives.be.Eindproject.java.backend.dto.WishlistRequest;
import vives.be.Eindproject.java.backend.dto.WishlistResponse;
import vives.be.Eindproject.java.backend.service.WishlistService;

@RestController
@RequestMapping("/api/users/{userId}/wishlist")
public class WishlistController {

	private final WishlistService wishlistService;

	public WishlistController(WishlistService wishlistService) {
		this.wishlistService = wishlistService;
	}

	@GetMapping
	public ResponseEntity<List<WishlistResponse>> getWishlist(@PathVariable Long userId) {
		return ResponseEntity.ok(wishlistService.findAll(userId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<WishlistResponse> getWishlistItem(
			@PathVariable Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(wishlistService.findById(userId, id));
	}

	@PostMapping
	public ResponseEntity<WishlistResponse> addWishlistItem(
			@PathVariable Long userId, @Valid @RequestBody WishlistRequest request) {
		WishlistResponse created = wishlistService.create(userId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<WishlistResponse> updateWishlistItem(
			@PathVariable Long userId, @PathVariable Long id, @Valid @RequestBody WishlistRequest request) {
		return ResponseEntity.ok(wishlistService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteWishlistItem(@PathVariable Long userId, @PathVariable Long id) {
		wishlistService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

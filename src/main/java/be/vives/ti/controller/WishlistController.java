package be.vives.ti.controller;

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

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.WishlistRequest;
import be.vives.ti.dto.WishlistResponse;
import be.vives.ti.security.CurrentUserId;
import be.vives.ti.service.WishlistService;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

	private final WishlistService wishlistService;

	public WishlistController(WishlistService wishlistService) {
		this.wishlistService = wishlistService;
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.Unauthorized
	@Operation(summary = "USER: list your wishlist items")
	public ResponseEntity<List<WishlistResponse>> getAll(@CurrentUserId Long userId) {
		return ResponseEntity.ok(wishlistService.findAll(userId));
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: one of your wishlist items")
	public ResponseEntity<WishlistResponse> getOne(@CurrentUserId Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(wishlistService.findById(userId, id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.Conflict
	@ApiErrors.UnusableData
	@ApiErrors.ExternalApiFailed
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
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@ApiErrors.Conflict
	@ApiErrors.UnusableData
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "USER: update a wishlist item")
	public ResponseEntity<WishlistResponse> update(
			@CurrentUserId Long userId, @PathVariable Long id, @Valid @RequestBody WishlistRequest request) {
		return ResponseEntity.ok(wishlistService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: delete a wishlist item")
	public ResponseEntity<Void> delete(@CurrentUserId Long userId, @PathVariable Long id) {
		wishlistService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

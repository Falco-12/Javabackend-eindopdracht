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
import be.vives.ti.dto.ReviewRequest;
import be.vives.ti.dto.ReviewResponse;
import be.vives.ti.security.CurrentUserId;
import be.vives.ti.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

	private final ReviewService reviewService;

	public ReviewController(ReviewService reviewService) {
		this.reviewService = reviewService;
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.Unauthorized
	@Operation(summary = "USER: list your reviews")
	public ResponseEntity<List<ReviewResponse>> getAll(@CurrentUserId Long userId) {
		return ResponseEntity.ok(reviewService.findAll(userId));
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: one of your reviews")
	public ResponseEntity<ReviewResponse> getOne(@CurrentUserId Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(reviewService.findById(userId, id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.Conflict
	@ApiErrors.UnusableData
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "USER: add a review")
	public ResponseEntity<ReviewResponse> create(@CurrentUserId Long userId, @Valid @RequestBody ReviewRequest request) {
		ReviewResponse created = reviewService.create(userId, request);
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
	@Operation(summary = "USER: update a review")
	public ResponseEntity<ReviewResponse> update(
			@CurrentUserId Long userId, @PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
		return ResponseEntity.ok(reviewService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: delete a review")
	public ResponseEntity<Void> delete(@CurrentUserId Long userId, @PathVariable Long id) {
		reviewService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

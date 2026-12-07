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

import vives.be.Eindproject.java.backend.dto.ReviewRequest;
import vives.be.Eindproject.java.backend.dto.ReviewResponse;
import vives.be.Eindproject.java.backend.service.ReviewService;

@RestController
@RequestMapping("/api/users/{userId}/reviews")
public class ReviewController {

	private final ReviewService reviewService;

	public ReviewController(ReviewService reviewService) {
		this.reviewService = reviewService;
	}

	@GetMapping
	public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long userId) {
		return ResponseEntity.ok(reviewService.findAll(userId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ReviewResponse> getReview(@PathVariable Long userId, @PathVariable Long id) {
		return ResponseEntity.ok(reviewService.findById(userId, id));
	}

	@PostMapping
	public ResponseEntity<ReviewResponse> createReview(
			@PathVariable Long userId, @Valid @RequestBody ReviewRequest request) {
		ReviewResponse created = reviewService.create(userId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<ReviewResponse> updateReview(
			@PathVariable Long userId, @PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
		return ResponseEntity.ok(reviewService.update(userId, id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteReview(@PathVariable Long userId, @PathVariable Long id) {
		reviewService.delete(userId, id);
		return ResponseEntity.noContent().build();
	}
}

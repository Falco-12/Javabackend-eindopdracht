package be.vives.ti.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import be.vives.ti.config.ApiErrors;
import be.vives.ti.service.ReviewService;

@RestController
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {

	private final ReviewService reviewService;

	public AdminReviewController(ReviewService reviewService) {
		this.reviewService = reviewService;
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.Forbidden
	@ApiErrors.NotFound
	@Operation(summary = "ADMIN: delete any review")
	public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
		reviewService.deleteAsAdmin(id);
		return ResponseEntity.noContent().build();
	}
}

package vives.be.Eindproject.java.backend.controller;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import vives.be.Eindproject.java.backend.dto.LegoSetPageResponse;
import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.dto.ReviewResponse;
import vives.be.Eindproject.java.backend.dto.SetNumbers;
import vives.be.Eindproject.java.backend.service.LegoSetService;
import vives.be.Eindproject.java.backend.service.ReviewService;

@RestController
@RequestMapping("/api/sets")
public class LegoSetController {

	private final LegoSetService legoSetService;
	private final ReviewService reviewService;

	public LegoSetController(LegoSetService legoSetService, ReviewService reviewService) {
		this.legoSetService = legoSetService;
		this.reviewService = reviewService;
	}

	@GetMapping
	@SecurityRequirements
	@Operation(summary = "Public: all sets from Rebrickable, per page, optionally filtered by a search term")
	public ResponseEntity<LegoSetPageResponse> getSets(
			@RequestParam(required = false) @Size(min = 2, max = 100) String search,
			@RequestParam(defaultValue = "1") @Min(1) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return ResponseEntity.ok(legoSetService.findAll(search == null ? null : search.trim(), page, size));
	}

	@GetMapping("/{setNumber}")
	@Operation(summary = "USER, ADMIN: details of one set")
	public ResponseEntity<LegoSetResponse> getSet(
			@PathVariable @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber) {
		return ResponseEntity.ok(legoSetService.findBySetNumber(setNumber));
	}

	@GetMapping("/{setNumber}/reviews")
	@Operation(summary = "USER, ADMIN: all reviews of one set")
	public ResponseEntity<List<ReviewResponse>> getReviews(
			@PathVariable @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber) {
		return ResponseEntity.ok(reviewService.findAllBySetNumber(setNumber));
	}
}

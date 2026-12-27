package be.vives.ti.controller;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.LegoSetPageResponse;
import be.vives.ti.dto.LegoSetResponse;
import be.vives.ti.dto.PartResponse;
import be.vives.ti.dto.ReviewResponse;
import be.vives.ti.dto.SetNumbers;
import be.vives.ti.dto.SetSearchRequest;
import be.vives.ti.service.LegoSetService;
import be.vives.ti.service.ReviewService;

@RestController
@RequestMapping("/api/sets")
@SecurityRequirements
public class LegoSetController {

	private final LegoSetService legoSetService;
	private final ReviewService reviewService;

	public LegoSetController(LegoSetService legoSetService, ReviewService reviewService) {
		this.legoSetService = legoSetService;
		this.reviewService = reviewService;
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.NotFound
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "Public: all sets from Rebrickable, per page, optionally filtered and sorted")
	public ResponseEntity<LegoSetPageResponse> getSets(
			@Valid SetSearchRequest filter,
			@RequestParam(defaultValue = "1") @Min(1) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return ResponseEntity.ok(legoSetService.findAll(filter, page, size));
	}

	@GetMapping("/{setNumber}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.NotFound
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "Public: details of one set")
	public ResponseEntity<LegoSetResponse> getSet(
			@PathVariable @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber) {
		return ResponseEntity.ok(legoSetService.findBySetNumber(setNumber));
	}

	@GetMapping("/{setNumber}/parts")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.NotFound
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "Public: the parts of one set")
	public ResponseEntity<List<PartResponse>> getParts(
			@PathVariable @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber) {
		return ResponseEntity.ok(legoSetService.findParts(setNumber));
	}

	@GetMapping("/{setNumber}/reviews")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@Operation(summary = "Public: all reviews of one set")
	public ResponseEntity<List<ReviewResponse>> getReviews(
			@PathVariable @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber) {
		return ResponseEntity.ok(reviewService.findAllBySetNumber(setNumber));
	}
}

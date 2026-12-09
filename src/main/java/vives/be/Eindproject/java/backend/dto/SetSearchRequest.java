package vives.be.Eindproject.java.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The optional query parameters that filter and sort the list of sets. */
public record SetSearchRequest(
		@Size(min = 2, max = 100) String search,
		@Min(1) Integer themeId,
		@Min(1949) @Max(2100) Integer minYear,
		@Min(1949) @Max(2100) Integer maxYear,
		@Min(0) Integer minParts,
		@Min(0) Integer maxParts,
		@Pattern(regexp = "-?(name|year|parts)", message = "must be name, year or parts, optionally with - in front")
		String sort) {

	public SetSearchRequest {
		search = search == null ? null : search.trim();
	}

	@AssertTrue(message = "minYear must not be above maxYear")
	public boolean isYearRangeValid() {
		return minYear == null || maxYear == null || minYear <= maxYear;
	}

	@AssertTrue(message = "minParts must not be above maxParts")
	public boolean isPartsRangeValid() {
		return minParts == null || maxParts == null || minParts <= maxParts;
	}
}

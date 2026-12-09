package vives.be.Eindproject.java.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
		@NotBlank @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber,
		@NotNull @Min(1) @Max(5) Integer rating,
		@Size(max = 2000) String comment) {
}

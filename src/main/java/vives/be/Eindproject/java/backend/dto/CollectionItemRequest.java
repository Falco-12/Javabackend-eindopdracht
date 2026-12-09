package vives.be.Eindproject.java.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CollectionItemRequest(
		@NotBlank @Pattern(regexp = SetNumbers.PATTERN, message = SetNumbers.MESSAGE) String setNumber,
		@DecimalMin("0.0") @Digits(integer = 8, fraction = 2) BigDecimal purchasePrice,
		@PastOrPresent LocalDate purchaseDate,
		@Size(max = 100) String condition,
		@Size(max = 2000) String notes) {
}

package vives.be.Eindproject.java.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCollectionItemRequest(
		@NotBlank @Size(max = 255) String brickLinkSetId,
		@DecimalMin("0.0") BigDecimal purchasePrice,
		LocalDate purchaseDate,
		@Size(max = 100) String condition,
		@Size(max = 2000) String notes) {
}

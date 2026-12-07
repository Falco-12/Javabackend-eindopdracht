package vives.be.Eindproject.java.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CollectionItemResponse(
		Long id,
		Long collectionId,
		String brickLinkSetId,
		BigDecimal purchasePrice,
		LocalDate purchaseDate,
		String condition,
		String notes) {
}

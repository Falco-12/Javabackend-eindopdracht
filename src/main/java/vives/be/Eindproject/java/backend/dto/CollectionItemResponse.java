package vives.be.Eindproject.java.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CollectionItemResponse(
		Long id,
		Long collectionId,
		LegoSetResponse set,
		BigDecimal purchasePrice,
		LocalDate purchaseDate,
		String condition,
		String notes) {
}

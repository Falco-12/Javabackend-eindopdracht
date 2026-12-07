package vives.be.Eindproject.java.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record WishlistRequest(
		@NotBlank @Size(max = 255) String brickLinkSetId,
		@NotNull @Min(1) Integer priority) {
}

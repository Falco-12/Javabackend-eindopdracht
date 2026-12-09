package vives.be.Eindproject.java.backend.dto;

public record PartResponse(
		String partNumber, String name, String imageUrl, String colorName, String colorHex, int quantity) {
}

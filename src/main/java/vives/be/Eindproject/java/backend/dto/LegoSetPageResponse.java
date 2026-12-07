package vives.be.Eindproject.java.backend.dto;

import java.util.List;

public record LegoSetPageResponse(List<LegoSetResponse> sets, int page, int size, int totalElements, int totalPages) {
}

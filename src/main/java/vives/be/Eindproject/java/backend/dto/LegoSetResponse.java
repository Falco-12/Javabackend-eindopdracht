package vives.be.Eindproject.java.backend.dto;

import vives.be.Eindproject.java.backend.model.LegoSet;

public record LegoSetResponse(String setNumber, String name, Integer year, Integer numParts, String imageUrl) {

	public static LegoSetResponse from(LegoSet set) {
		return new LegoSetResponse(
				set.getSetNumber(), set.getName(), set.getReleaseYear(), set.getNumParts(), set.getImageUrl());
	}
}

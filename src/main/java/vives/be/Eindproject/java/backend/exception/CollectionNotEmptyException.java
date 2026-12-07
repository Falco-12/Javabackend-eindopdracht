package vives.be.Eindproject.java.backend.exception;

public class CollectionNotEmptyException extends RuntimeException {

	public CollectionNotEmptyException(Long id) {
		super("Collection with id " + id + " still contains items");
	}
}

package vives.be.Eindproject.java.backend.exception;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String resource, Long id) {
		super(resource + " with id " + id + " was not found");
	}
}

package vives.be.Eindproject.java.backend.exception;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String resource, Object id) {
		super(resource + " " + id + " was not found");
	}
}

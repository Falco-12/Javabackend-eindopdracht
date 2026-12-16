package be.vives.ti.exception;

/** The request conflicts with existing data. */
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}
}

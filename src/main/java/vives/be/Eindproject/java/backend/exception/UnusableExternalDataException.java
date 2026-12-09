package vives.be.Eindproject.java.backend.exception;

/** The external API gave no usable data. */
public class UnusableExternalDataException extends RuntimeException {

	public UnusableExternalDataException(String message) {
		super(message);
	}
}

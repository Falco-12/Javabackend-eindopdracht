package be.vives.ti.exception;

/** The external API could not be reached or returned an error. */
public class ExternalApiException extends RuntimeException {

	public ExternalApiException(String message, Throwable cause) {
		super(message, cause);
	}
}

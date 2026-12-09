package vives.be.Eindproject.java.backend.dto;

/** Format of a Rebrickable set number, for example 10295-1. */
public final class SetNumbers {

	public static final String PATTERN = "\\s*[A-Za-z0-9][A-Za-z0-9._-]{0,39}\\s*";

	public static final String MESSAGE = "must be a set number such as 10295-1";

	private SetNumbers() {
	}
}

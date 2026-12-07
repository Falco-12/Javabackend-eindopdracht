package vives.be.Eindproject.java.backend.dto;

import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** There is deliberately no role field: new accounts always get the USER role. */
public record RegisterRequest(
		@NotBlank @Size(max = 100) String username,
		@NotBlank @Email @Size(max = 254) String email,
		@NotBlank @Size(min = 8, max = 72) String password) {

	/** BCrypt only accepts 72 bytes, which is fewer than 72 characters for non-ASCII input. */
	@JsonIgnore
	@AssertTrue(message = "must be at most 72 bytes")
	public boolean isPasswordWithinByteLimit() {
		return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
	}
}

package vives.be.Eindproject.java.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The accounts that are created at startup, one for each role. */
@ConfigurationProperties("app.default-users")
public record DefaultUsersProperties(Account admin, Account user) {

	public record Account(String username, String email, String password) {
	}
}

package vives.be.Eindproject.java.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import vives.be.Eindproject.java.backend.model.Role;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Component
@EnableConfigurationProperties(DefaultUsersProperties.class)
public class DefaultUsersInitializer implements ApplicationRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final DefaultUsersProperties properties;

	public DefaultUsersInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
			DefaultUsersProperties properties) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.properties = properties;
	}

	@Override
	public void run(ApplicationArguments args) {
		createIfMissing(properties.admin(), Role.ADMIN);
		createIfMissing(properties.user(), Role.USER);
	}

	private void createIfMissing(DefaultUsersProperties.Account account, Role role) {
		if (!userRepository.existsByUsername(account.username())) {
			userRepository.save(new User(
					account.username(), account.email(), passwordEncoder.encode(account.password()), role));
		}
	}
}

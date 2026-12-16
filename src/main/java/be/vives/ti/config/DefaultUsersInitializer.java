package be.vives.ti.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.model.Collection;
import be.vives.ti.model.Role;
import be.vives.ti.model.User;
import be.vives.ti.dao.CollectionRepository;
import be.vives.ti.dao.UserRepository;

@Component
@EnableConfigurationProperties(DefaultUsersProperties.class)
public class DefaultUsersInitializer implements ApplicationRunner {

	private final UserRepository userRepository;
	private final CollectionRepository collectionRepository;
	private final PasswordEncoder passwordEncoder;
	private final DefaultUsersProperties properties;

	public DefaultUsersInitializer(UserRepository userRepository, CollectionRepository collectionRepository,
			PasswordEncoder passwordEncoder,
			DefaultUsersProperties properties) {
		this.userRepository = userRepository;
		this.collectionRepository = collectionRepository;
		this.passwordEncoder = passwordEncoder;
		this.properties = properties;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		createIfMissing(properties.admin(), Role.ADMIN);
		createIfMissing(properties.user(), Role.USER);
		// Accounts that existed before the main collection get theirs now,
		// admins included, since they have collections too.
		userRepository.findAll().forEach(user -> {
			if (!collectionRepository.existsByOwnerIdAndMainTrue(user.getId())) {
				collectionRepository.save(Collection.main(user));
			}
		});
	}

	private void createIfMissing(DefaultUsersProperties.Account account, Role role) {
		if (!userRepository.existsByUsername(account.username())) {
			userRepository.save(new User(
					account.username(), account.email(), passwordEncoder.encode(account.password()), role));
		}
	}
}

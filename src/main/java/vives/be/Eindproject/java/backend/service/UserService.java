package vives.be.Eindproject.java.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import vives.be.Eindproject.java.backend.dto.CreateUserRequest;
import vives.be.Eindproject.java.backend.dto.UserResponse;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.exception.UserAlreadyExistsException;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Service
@Transactional
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public UserResponse create(CreateUserRequest request) {
		String username = request.username().trim();
		String email = request.email().trim();
		if (userRepository.existsByUsername(username)) {
			throw new UserAlreadyExistsException("username");
		}
		if (userRepository.existsByEmail(email)) {
			throw new UserAlreadyExistsException("email");
		}

		User user = new User(username, email, passwordEncoder.encode(request.password()));
		return toResponse(userRepository.save(user));
	}

	@Transactional(readOnly = true)
	public UserResponse findById(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User", id));
		return toResponse(user);
	}

	private static UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
	}
}

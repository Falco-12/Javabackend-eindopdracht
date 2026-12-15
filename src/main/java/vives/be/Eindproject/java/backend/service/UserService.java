package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.RegisterRequest;
import vives.be.Eindproject.java.backend.dto.UserResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Collection;
import vives.be.Eindproject.java.backend.model.Role;
import vives.be.Eindproject.java.backend.model.User;
import vives.be.Eindproject.java.backend.repository.CollectionRepository;
import vives.be.Eindproject.java.backend.repository.ReviewRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;
import vives.be.Eindproject.java.backend.repository.WishlistItemRepository;

@Service
@Transactional
public class UserService {

	private final UserRepository userRepository;
	private final CollectionRepository collectionRepository;
	private final ReviewRepository reviewRepository;
	private final WishlistItemRepository wishlistItemRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, CollectionRepository collectionRepository,
			ReviewRepository reviewRepository, WishlistItemRepository wishlistItemRepository,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.collectionRepository = collectionRepository;
		this.reviewRepository = reviewRepository;
		this.wishlistItemRepository = wishlistItemRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public UserResponse register(RegisterRequest request) {
		String username = request.username().trim();
		String email = request.email().trim();
		if (userRepository.existsByUsername(username)) {
			throw new ConflictException("A user with that username already exists");
		}
		if (userRepository.existsByEmail(email)) {
			throw new ConflictException("A user with that email already exists");
		}
		User user = new User(username, email, passwordEncoder.encode(request.password()), Role.USER);
		User saved = userRepository.save(user);
		collectionRepository.save(Collection.main(saved));
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public UserResponse findById(Long id) {
		return toResponse(find(id));
	}

	@Transactional(readOnly = true)
	public List<UserResponse> findAll() {
		return userRepository.findAll().stream().map(UserService::toResponse).toList();
	}

	public void delete(Long currentUserId, Long id) {
		if (currentUserId.equals(id)) {
			throw new ConflictException("You cannot delete your own account");
		}
		User user = find(id);
		reviewRepository.deleteAllByUserId(id);
		wishlistItemRepository.deleteAllByUserId(id);
		collectionRepository.deleteAll(collectionRepository.findAllByOwnerIdOrderByCreatedAtDesc(id));
		userRepository.delete(user);
	}

	public UserResponse promote(Long id) {
		User user = find(id);
		if (user.getRole() == Role.ADMIN) {
			throw new ConflictException("That user is already an admin");
		}
		user.setRole(Role.ADMIN);
		return toResponse(user);
	}

	private User find(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User", id));
	}

	private static UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
	}
}

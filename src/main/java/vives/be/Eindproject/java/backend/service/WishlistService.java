package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.WishlistRequest;
import vives.be.Eindproject.java.backend.dto.WishlistResponse;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Wishlist;
import vives.be.Eindproject.java.backend.repository.UserRepository;
import vives.be.Eindproject.java.backend.repository.WishlistRepository;

@Service
@Transactional
public class WishlistService {

	private final WishlistRepository wishlistRepository;
	private final UserRepository userRepository;

	public WishlistService(WishlistRepository wishlistRepository, UserRepository userRepository) {
		this.wishlistRepository = wishlistRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<WishlistResponse> findAll(Long userId) {
		requireUser(userId);
		return wishlistRepository.findAllByUserIdOrderByPriorityAscAddedAtDesc(userId)
				.stream()
				.map(WishlistService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public WishlistResponse findById(Long userId, Long id) {
		return toResponse(findOwnedWishlist(userId, id));
	}

	public WishlistResponse create(Long userId, WishlistRequest request) {
		requireUser(userId);
		Wishlist wishlist = new Wishlist(userId, request.brickLinkSetId().trim(), request.priority());
		return toResponse(wishlistRepository.save(wishlist));
	}

	public WishlistResponse update(Long userId, Long id, WishlistRequest request) {
		Wishlist wishlist = findOwnedWishlist(userId, id);
		wishlist.setBrickLinkSetId(request.brickLinkSetId().trim());
		wishlist.setPriority(request.priority());
		return toResponse(wishlistRepository.save(wishlist));
	}

	public void delete(Long userId, Long id) {
		wishlistRepository.delete(findOwnedWishlist(userId, id));
	}

	private void requireUser(Long userId) {
		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User", userId);
		}
	}

	private Wishlist findOwnedWishlist(Long userId, Long id) {
		requireUser(userId);
		return wishlistRepository.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Wishlist item", id));
	}

	private static WishlistResponse toResponse(Wishlist wishlist) {
		return new WishlistResponse(
				wishlist.getId(),
				wishlist.getUserId(),
				wishlist.getBrickLinkSetId(),
				wishlist.getPriority(),
				wishlist.getAddedAt());
	}
}

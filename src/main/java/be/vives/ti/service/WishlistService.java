package be.vives.ti.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.dto.LegoSetResponse;
import be.vives.ti.dto.WishlistRequest;
import be.vives.ti.dto.WishlistResponse;
import be.vives.ti.exception.ConflictException;
import be.vives.ti.exception.ResourceNotFoundException;
import be.vives.ti.model.WishlistItem;
import be.vives.ti.dao.UserRepository;
import be.vives.ti.dao.WishlistItemRepository;

@Service
@Transactional
public class WishlistService {

	private final WishlistItemRepository wishlistItemRepository;
	private final UserRepository userRepository;
	private final LegoSetService legoSetService;

	public WishlistService(WishlistItemRepository wishlistItemRepository, UserRepository userRepository,
			LegoSetService legoSetService) {
		this.wishlistItemRepository = wishlistItemRepository;
		this.userRepository = userRepository;
		this.legoSetService = legoSetService;
	}

	@Transactional(readOnly = true)
	public List<WishlistResponse> findAll(Long userId) {
		return wishlistItemRepository.findAllByUserIdOrderByPriorityAscAddedAtDesc(userId)
				.stream()
				.map(WishlistService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public WishlistResponse findById(Long userId, Long id) {
		return toResponse(findOwned(userId, id));
	}

	public WishlistResponse create(Long userId, WishlistRequest request) {
		String setNumber = request.setNumber().trim();
		requireNotListed(userId, setNumber);
		WishlistItem item = new WishlistItem(
				userRepository.getReferenceById(userId),
				legoSetService.getOrImport(setNumber),
				request.priority());
		return toResponse(wishlistItemRepository.save(item));
	}

	public WishlistResponse update(Long userId, Long id, WishlistRequest request) {
		WishlistItem item = findOwned(userId, id);
		String setNumber = request.setNumber().trim();
		if (!item.getLegoSet().getSetNumber().equals(setNumber)) {
			requireNotListed(userId, setNumber);
			item.setLegoSet(legoSetService.getOrImport(setNumber));
		}
		item.setPriority(request.priority());
		return toResponse(item);
	}

	public void delete(Long userId, Long id) {
		wishlistItemRepository.delete(findOwned(userId, id));
	}

	private void requireNotListed(Long userId, String setNumber) {
		if (wishlistItemRepository.existsByUserIdAndLegoSetSetNumber(userId, setNumber)) {
			throw new ConflictException("Set " + setNumber + " is already on your wishlist");
		}
	}

	private WishlistItem findOwned(Long userId, Long id) {
		return wishlistItemRepository.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Wishlist item", id));
	}

	private static WishlistResponse toResponse(WishlistItem item) {
		return new WishlistResponse(
				item.getId(),
				LegoSetResponse.from(item.getLegoSet()),
				item.getPriority(),
				item.getAddedAt());
	}
}

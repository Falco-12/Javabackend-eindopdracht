package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.CollectionItemResponse;
import vives.be.Eindproject.java.backend.dto.CreateCollectionItemRequest;
import vives.be.Eindproject.java.backend.dto.UpdateCollectionItemRequest;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.CollectionItem;
import vives.be.Eindproject.java.backend.repository.CollectionItemRepository;
import vives.be.Eindproject.java.backend.repository.CollectionRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Service
@Transactional
public class CollectionItemService {

	private final CollectionItemRepository collectionItemRepository;
	private final CollectionRepository collectionRepository;
	private final UserRepository userRepository;

	public CollectionItemService(CollectionItemRepository collectionItemRepository,
			CollectionRepository collectionRepository, UserRepository userRepository) {
		this.collectionItemRepository = collectionItemRepository;
		this.collectionRepository = collectionRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<CollectionItemResponse> findAll(Long userId, Long collectionId) {
		requireOwnedCollection(userId, collectionId);
		return collectionItemRepository.findAllByCollectionIdOrderById(collectionId)
				.stream()
				.map(CollectionItemService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public CollectionItemResponse findById(Long userId, Long collectionId, Long id) {
		requireOwnedCollection(userId, collectionId);
		return toResponse(findCollectionItem(collectionId, id));
	}

	public CollectionItemResponse create(Long userId, Long collectionId, CreateCollectionItemRequest request) {
		requireOwnedCollection(userId, collectionId);
		CollectionItem item = new CollectionItem(
				collectionId,
				request.brickLinkSetId().trim(),
				request.purchasePrice(),
				request.purchaseDate(),
				request.condition(),
				request.notes());
		return toResponse(collectionItemRepository.save(item));
	}

	public CollectionItemResponse update(
			Long userId, Long collectionId, Long id, UpdateCollectionItemRequest request) {
		requireOwnedCollection(userId, collectionId);
		CollectionItem item = findCollectionItem(collectionId, id);
		item.setBrickLinkSetId(request.brickLinkSetId().trim());
		item.setPurchasePrice(request.purchasePrice());
		item.setPurchaseDate(request.purchaseDate());
		item.setCondition(request.condition());
		item.setNotes(request.notes());
		return toResponse(collectionItemRepository.save(item));
	}

	public void delete(Long userId, Long collectionId, Long id) {
		requireOwnedCollection(userId, collectionId);
		collectionItemRepository.delete(findCollectionItem(collectionId, id));
	}

	private void requireOwnedCollection(Long userId, Long collectionId) {
		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User", userId);
		}
		if (!collectionRepository.existsByIdAndUserId(collectionId, userId)) {
			throw new ResourceNotFoundException("Collection", collectionId);
		}
	}

	private CollectionItem findCollectionItem(Long collectionId, Long id) {
		return collectionItemRepository.findByIdAndCollectionId(id, collectionId)
				.orElseThrow(() -> new ResourceNotFoundException("Collection item", id));
	}

	private static CollectionItemResponse toResponse(CollectionItem item) {
		return new CollectionItemResponse(
				item.getId(),
				item.getCollectionId(),
				item.getBrickLinkSetId(),
				item.getPurchasePrice(),
				item.getPurchaseDate(),
				item.getCondition(),
				item.getNotes());
	}
}

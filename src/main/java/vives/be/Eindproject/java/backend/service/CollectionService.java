package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.CollectionResponse;
import vives.be.Eindproject.java.backend.dto.CreateCollectionRequest;
import vives.be.Eindproject.java.backend.dto.UpdateCollectionRequest;
import vives.be.Eindproject.java.backend.exception.CollectionNotEmptyException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Collection;
import vives.be.Eindproject.java.backend.repository.CollectionItemRepository;
import vives.be.Eindproject.java.backend.repository.CollectionRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Service
@Transactional
public class CollectionService {

	private final CollectionRepository collectionRepository;
	private final CollectionItemRepository collectionItemRepository;
	private final UserRepository userRepository;

	public CollectionService(CollectionRepository collectionRepository,
			CollectionItemRepository collectionItemRepository, UserRepository userRepository) {
		this.collectionRepository = collectionRepository;
		this.collectionItemRepository = collectionItemRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<CollectionResponse> findAllByUserId(Long userId) {
		requireUser(userId);
		return collectionRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
				.stream()
				.map(CollectionService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public CollectionResponse findById(Long userId, Long id) {
		return toResponse(findOwnedCollection(userId, id));
	}

	public CollectionResponse create(Long userId, CreateCollectionRequest request) {
		requireUser(userId);
		Collection collection = new Collection(request.name().trim(), request.description(), userId);
		return toResponse(collectionRepository.save(collection));
	}

	public CollectionResponse update(Long userId, Long id, UpdateCollectionRequest request) {
		Collection collection = findOwnedCollection(userId, id);
		collection.setName(request.name().trim());
		collection.setDescription(request.description());
		return toResponse(collectionRepository.save(collection));
	}

	public void delete(Long userId, Long id) {
		Collection collection = findOwnedCollection(userId, id);
		if (collectionItemRepository.existsByCollectionId(id)) {
			throw new CollectionNotEmptyException(id);
		}
		collectionRepository.delete(collection);
	}

	private void requireUser(Long userId) {
		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User", userId);
		}
	}

	private Collection findOwnedCollection(Long userId, Long id) {
		requireUser(userId);
		return collectionRepository.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Collection", id));
	}

	private static CollectionResponse toResponse(Collection collection) {
		return new CollectionResponse(
				collection.getId(),
				collection.getName(),
				collection.getDescription(),
				collection.getUserId(),
				collection.getCreatedAt());
	}
}

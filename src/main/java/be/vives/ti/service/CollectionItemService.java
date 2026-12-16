package be.vives.ti.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.dto.CollectionItemRequest;
import be.vives.ti.dto.CollectionItemResponse;
import be.vives.ti.dto.LegoSetResponse;
import be.vives.ti.exception.ResourceNotFoundException;
import be.vives.ti.model.Collection;
import be.vives.ti.model.CollectionItem;
import be.vives.ti.dao.CollectionItemRepository;

@Service
@Transactional
public class CollectionItemService {

	private final CollectionItemRepository collectionItemRepository;
	private final CollectionService collectionService;
	private final LegoSetService legoSetService;

	public CollectionItemService(CollectionItemRepository collectionItemRepository,
			CollectionService collectionService, LegoSetService legoSetService) {
		this.collectionItemRepository = collectionItemRepository;
		this.collectionService = collectionService;
		this.legoSetService = legoSetService;
	}

	@Transactional(readOnly = true)
	public List<CollectionItemResponse> findAll(Long userId, Long collectionId) {
		collectionService.findOwned(userId, collectionId);
		return collectionItemRepository.findAllByCollectionIdOrderById(collectionId)
				.stream()
				.map(CollectionItemService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public CollectionItemResponse findById(Long userId, Long collectionId, Long id) {
		return toResponse(findOwned(userId, collectionId, id));
	}

	public CollectionItemResponse create(Long userId, Long collectionId, CollectionItemRequest request) {
		Collection collection = collectionService.findOwned(userId, collectionId);
		CollectionItem item = new CollectionItem(
				legoSetService.getOrImport(request.setNumber().trim()),
				request.purchasePrice(),
				request.purchaseDate(),
				request.condition(),
				request.notes());
		collection.addItem(item);
		return toResponse(collectionItemRepository.save(item));
	}

	public CollectionItemResponse update(Long userId, Long collectionId, Long id, CollectionItemRequest request) {
		CollectionItem item = findOwned(userId, collectionId, id);
		item.setLegoSet(legoSetService.getOrImport(request.setNumber().trim()));
		item.setPurchasePrice(request.purchasePrice());
		item.setPurchaseDate(request.purchaseDate());
		item.setCondition(request.condition());
		item.setNotes(request.notes());
		return toResponse(item);
	}

	public void delete(Long userId, Long collectionId, Long id) {
		collectionItemRepository.delete(findOwned(userId, collectionId, id));
	}

	private CollectionItem findOwned(Long userId, Long collectionId, Long id) {
		collectionService.findOwned(userId, collectionId);
		return collectionItemRepository.findByIdAndCollectionId(id, collectionId)
				.orElseThrow(() -> new ResourceNotFoundException("Collection item", id));
	}

	private static CollectionItemResponse toResponse(CollectionItem item) {
		return new CollectionItemResponse(
				item.getId(),
				item.getCollection().getId(),
				LegoSetResponse.from(item.getLegoSet()),
				item.getPurchasePrice(),
				item.getPurchaseDate(),
				item.getCondition(),
				item.getNotes());
	}
}

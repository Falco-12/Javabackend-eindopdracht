package vives.be.Eindproject.java.backend.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import vives.be.Eindproject.java.backend.dto.CollectionItemResponse;
import vives.be.Eindproject.java.backend.dto.CreateCollectionItemRequest;
import vives.be.Eindproject.java.backend.dto.UpdateCollectionItemRequest;
import vives.be.Eindproject.java.backend.service.CollectionItemService;

@RestController
@RequestMapping("/api/users/{userId}/collections/{collectionId}/items")
public class CollectionItemController {

	private final CollectionItemService collectionItemService;

	public CollectionItemController(CollectionItemService collectionItemService) {
		this.collectionItemService = collectionItemService;
	}

	@GetMapping
	public ResponseEntity<List<CollectionItemResponse>> getItems(
			@PathVariable Long userId, @PathVariable Long collectionId) {
		return ResponseEntity.ok(collectionItemService.findAll(userId, collectionId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<CollectionItemResponse> getItem(
			@PathVariable Long userId, @PathVariable Long collectionId, @PathVariable Long id) {
		return ResponseEntity.ok(collectionItemService.findById(userId, collectionId, id));
	}

	@PostMapping
	public ResponseEntity<CollectionItemResponse> createItem(
			@PathVariable Long userId,
			@PathVariable Long collectionId,
			@Valid @RequestBody CreateCollectionItemRequest request) {
		CollectionItemResponse created = collectionItemService.create(userId, collectionId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	public ResponseEntity<CollectionItemResponse> updateItem(
			@PathVariable Long userId,
			@PathVariable Long collectionId,
			@PathVariable Long id,
			@Valid @RequestBody UpdateCollectionItemRequest request) {
		return ResponseEntity.ok(collectionItemService.update(userId, collectionId, id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteItem(
			@PathVariable Long userId, @PathVariable Long collectionId, @PathVariable Long id) {
		collectionItemService.delete(userId, collectionId, id);
		return ResponseEntity.noContent().build();
	}
}

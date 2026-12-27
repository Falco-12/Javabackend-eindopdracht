package be.vives.ti.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;

import be.vives.ti.config.ApiErrors;
import be.vives.ti.dto.CollectionItemRequest;
import be.vives.ti.dto.CollectionItemResponse;
import be.vives.ti.security.CurrentUserId;
import be.vives.ti.service.CollectionItemService;

@RestController
@RequestMapping("/api/collections/{collectionId}/items")
public class CollectionItemController {

	private final CollectionItemService collectionItemService;

	public CollectionItemController(CollectionItemService collectionItemService) {
		this.collectionItemService = collectionItemService;
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: list the items of a collection")
	public ResponseEntity<List<CollectionItemResponse>> getItems(
			@CurrentUserId Long userId, @PathVariable Long collectionId) {
		return ResponseEntity.ok(collectionItemService.findAll(userId, collectionId));
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: one item of a collection")
	public ResponseEntity<CollectionItemResponse> getItem(
			@CurrentUserId Long userId, @PathVariable Long collectionId, @PathVariable Long id) {
		return ResponseEntity.ok(collectionItemService.findById(userId, collectionId, id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@ApiErrors.UnusableData
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "USER: add a set to a collection")
	public ResponseEntity<CollectionItemResponse> createItem(
			@CurrentUserId Long userId,
			@PathVariable Long collectionId,
			@Valid @RequestBody CollectionItemRequest request) {
		CollectionItemResponse created = collectionItemService.create(userId, collectionId, request);
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@ApiErrors.UnusableData
	@ApiErrors.ExternalApiFailed
	@Operation(summary = "USER: update an item")
	public ResponseEntity<CollectionItemResponse> updateItem(
			@CurrentUserId Long userId,
			@PathVariable Long collectionId,
			@PathVariable Long id,
			@Valid @RequestBody CollectionItemRequest request) {
		return ResponseEntity.ok(collectionItemService.update(userId, collectionId, id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@ApiErrors.BadRequest
	@ApiErrors.Unauthorized
	@ApiErrors.NotFound
	@Operation(summary = "USER: remove an item from a collection")
	public ResponseEntity<Void> deleteItem(
			@CurrentUserId Long userId, @PathVariable Long collectionId, @PathVariable Long id) {
		collectionItemService.delete(userId, collectionId, id);
		return ResponseEntity.noContent().build();
	}
}

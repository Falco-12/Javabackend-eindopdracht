package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.dto.ReviewRequest;
import vives.be.Eindproject.java.backend.dto.ReviewResponse;
import vives.be.Eindproject.java.backend.exception.ConflictException;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.model.Review;
import vives.be.Eindproject.java.backend.repository.ReviewRepository;
import vives.be.Eindproject.java.backend.repository.UserRepository;

@Service
@Transactional
public class ReviewService {

	private final ReviewRepository reviewRepository;
	private final UserRepository userRepository;
	private final LegoSetService legoSetService;

	public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository,
			LegoSetService legoSetService) {
		this.reviewRepository = reviewRepository;
		this.userRepository = userRepository;
		this.legoSetService = legoSetService;
	}

	@Transactional(readOnly = true)
	public List<ReviewResponse> findAll(Long userId) {
		return reviewRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
				.stream()
				.map(ReviewService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<ReviewResponse> findAllBySetNumber(String setNumber) {
		return reviewRepository.findAllByLegoSetSetNumberOrderByCreatedAtDesc(setNumber)
				.stream()
				.map(ReviewService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public ReviewResponse findById(Long userId, Long id) {
		return toResponse(findOwned(userId, id));
	}

	public ReviewResponse create(Long userId, ReviewRequest request) {
		String setNumber = request.setNumber().trim();
		requireNotReviewed(userId, setNumber);
		Review review = new Review(
				userRepository.getReferenceById(userId),
				legoSetService.getOrImport(setNumber),
				request.rating(),
				request.comment());
		return toResponse(reviewRepository.save(review));
	}

	public ReviewResponse update(Long userId, Long id, ReviewRequest request) {
		Review review = findOwned(userId, id);
		String setNumber = request.setNumber().trim();
		if (!review.getLegoSet().getSetNumber().equals(setNumber)) {
			requireNotReviewed(userId, setNumber);
			review.setLegoSet(legoSetService.getOrImport(setNumber));
		}
		review.setRating(request.rating());
		review.setComment(request.comment());
		return toResponse(review);
	}

	public void delete(Long userId, Long id) {
		reviewRepository.delete(findOwned(userId, id));
	}

	/** Moderation: removes a review regardless of who wrote it. */
	public void deleteAsAdmin(Long id) {
		Review review = reviewRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Review", id));
		reviewRepository.delete(review);
	}

	private void requireNotReviewed(Long userId, String setNumber) {
		if (reviewRepository.existsByUserIdAndLegoSetSetNumber(userId, setNumber)) {
			throw new ConflictException("You already reviewed set " + setNumber);
		}
	}

	private Review findOwned(Long userId, Long id) {
		return reviewRepository.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Review", id));
	}

	private static ReviewResponse toResponse(Review review) {
		return new ReviewResponse(
				review.getId(),
				review.getUser().getUsername(),
				LegoSetResponse.from(review.getLegoSet()),
				review.getRating(),
				review.getComment(),
				review.getCreatedAt());
	}
}

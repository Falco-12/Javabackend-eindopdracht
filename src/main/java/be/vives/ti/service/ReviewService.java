package be.vives.ti.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.dto.LegoSetResponse;
import be.vives.ti.dto.ReviewRequest;
import be.vives.ti.dto.ReviewResponse;
import be.vives.ti.exception.ConflictException;
import be.vives.ti.exception.ResourceNotFoundException;
import be.vives.ti.model.Review;
import be.vives.ti.dao.ReviewRepository;
import be.vives.ti.dao.UserRepository;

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

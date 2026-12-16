package be.vives.ti.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import be.vives.ti.client.RebrickableGateway;
import be.vives.ti.client.RebrickableSearchResult;
import be.vives.ti.client.RebrickableSet;
import be.vives.ti.dto.LegoSetPageResponse;
import be.vives.ti.dto.LegoSetResponse;
import be.vives.ti.dto.PartResponse;
import be.vives.ti.dto.SetSearchRequest;
import be.vives.ti.exception.ResourceNotFoundException;
import be.vives.ti.exception.UnusableExternalDataException;
import be.vives.ti.model.LegoSet;
import be.vives.ti.dao.LegoSetRepository;

@Service
@Transactional
public class LegoSetService {

	private final LegoSetRepository legoSetRepository;
	private final RebrickableGateway rebrickable;

	public LegoSetService(LegoSetRepository legoSetRepository, RebrickableGateway rebrickable) {
		this.legoSetRepository = legoSetRepository;
		this.rebrickable = rebrickable;
	}

	/** Returns the stored set, importing it from Rebrickable the first time it is used. */
	public LegoSet getOrImport(String setNumber) {
		return legoSetRepository.findBySetNumber(setNumber).orElseGet(() -> {
			RebrickableSet set = rebrickable.findSet(setNumber)
					.orElseThrow(() -> new UnusableExternalDataException(
							"Set " + setNumber + " does not exist on Rebrickable"));
			return legoSetRepository.findBySetNumber(set.setNumber())
					.orElseGet(() -> legoSetRepository.save(new LegoSet(
							set.setNumber(), set.name(), set.year(), set.numParts(), set.imageUrl())));
		});
	}

	@Transactional(readOnly = true)
	public LegoSetResponse findBySetNumber(String setNumber) {
		return legoSetRepository.findBySetNumber(setNumber)
				.map(LegoSetResponse::from)
				.orElseGet(() -> rebrickable.findSet(setNumber)
						.map(LegoSetService::toResponse)
						.orElseThrow(() -> new ResourceNotFoundException("Set", setNumber)));
	}

	/** Only calls Rebrickable, so no database transaction is opened. */
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public LegoSetPageResponse findAll(SetSearchRequest filter, int page, int size) {
		RebrickableSearchResult result = rebrickable.listSets(filter, page, size)
				.orElseThrow(() -> new ResourceNotFoundException("Page", page));
		List<LegoSetResponse> sets = result.results().stream().map(LegoSetService::toResponse).toList();
		int totalPages = Math.ceilDiv(result.count(), size);
		return new LegoSetPageResponse(sets, page, size, result.count(), totalPages);
	}

	/** Only calls Rebrickable, so no database transaction is opened. */
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<PartResponse> findParts(String setNumber) {
		return rebrickable.listParts(setNumber)
				.orElseThrow(() -> new ResourceNotFoundException("Set", setNumber))
				.stream()
				.map(item -> new PartResponse(
						item.part().partNum(), item.part().name(), item.part().imageUrl(),
						item.color().name(), item.color().rgb(), item.quantity()))
				.sorted(Comparator.comparing(PartResponse::colorName, String.CASE_INSENSITIVE_ORDER)
						.thenComparing(PartResponse::name, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	private static LegoSetResponse toResponse(RebrickableSet set) {
		return new LegoSetResponse(set.setNumber(), set.name(), set.year(), set.numParts(), set.imageUrl());
	}
}

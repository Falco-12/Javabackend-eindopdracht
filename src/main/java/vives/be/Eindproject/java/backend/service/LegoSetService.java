package vives.be.Eindproject.java.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vives.be.Eindproject.java.backend.client.RebrickableGateway;
import vives.be.Eindproject.java.backend.client.RebrickableSet;
import vives.be.Eindproject.java.backend.dto.LegoSetResponse;
import vives.be.Eindproject.java.backend.exception.ResourceNotFoundException;
import vives.be.Eindproject.java.backend.exception.UnusableExternalDataException;
import vives.be.Eindproject.java.backend.model.LegoSet;
import vives.be.Eindproject.java.backend.repository.LegoSetRepository;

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

	public List<LegoSetResponse> search(String search) {
		return rebrickable.searchSets(search).stream().map(LegoSetService::toResponse).toList();
	}

	private static LegoSetResponse toResponse(RebrickableSet set) {
		return new LegoSetResponse(set.setNumber(), set.name(), set.year(), set.numParts(), set.imageUrl());
	}
}

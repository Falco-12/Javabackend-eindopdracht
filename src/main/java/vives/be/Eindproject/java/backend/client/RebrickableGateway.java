package vives.be.Eindproject.java.backend.client;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import vives.be.Eindproject.java.backend.dto.SetSearchRequest;
import vives.be.Eindproject.java.backend.exception.ExternalApiException;
import vives.be.Eindproject.java.backend.exception.UnusableExternalDataException;

/** Calls Rebrickable and translates its failures into our own exceptions. */
@Component
public class RebrickableGateway {

	private final RebrickableHttpClient client;

	public RebrickableGateway(RebrickableHttpClient client) {
		this.client = client;
	}

	/** Empty when Rebrickable does not know the set. */
	public Optional<RebrickableSet> findSet(String setNumber) {
		RebrickableSet set;
		try {
			set = client.getSet(setNumber);
		} catch (HttpClientErrorException.NotFound exception) {
			return Optional.empty();
		} catch (RestClientException exception) {
			throw unavailable(exception);
		}
		if (set == null || !set.isUsable()) {
			throw new UnusableExternalDataException("Rebrickable returned incomplete data for set " + setNumber);
		}
		return Optional.of(set);
	}

	/** All sets that match the filters. Empty when the page does not exist. */
	public Optional<RebrickableSearchResult> listSets(SetSearchRequest filter, int page, int size) {
		RebrickableSearchResult result;
		try {
			String ordering = filter.sort() == null ? null : filter.sort().replace("parts", "num_parts");
			result = client.listSets(filter.search(), filter.themeId(), filter.minYear(), filter.maxYear(),
					filter.minParts(), filter.maxParts(), ordering, page, size);
		} catch (HttpClientErrorException.NotFound exception) {
			return Optional.empty();
		} catch (RestClientException exception) {
			throw unavailable(exception);
		}
		if (result == null || result.count() == null || result.results() == null) {
			throw new UnusableExternalDataException("Rebrickable returned an incomplete list of sets");
		}
		List<RebrickableSet> usable = result.results().stream().filter(RebrickableSet::isUsable).toList();
		return Optional.of(new RebrickableSearchResult(result.count(), usable));
	}

	/** The parts of a set without the spares. Empty when Rebrickable does not know the set. */
	public Optional<List<RebrickableSetPart>> listParts(String setNumber) {
		RebrickablePartList parts;
		try {
			// One page of 1000 holds every part and colour of even the biggest sets.
			parts = client.listParts(setNumber, 1000);
		} catch (HttpClientErrorException.NotFound exception) {
			return Optional.empty();
		} catch (RestClientException exception) {
			throw unavailable(exception);
		}
		if (parts == null || parts.results() == null) {
			throw new UnusableExternalDataException("Rebrickable returned an incomplete list of parts for set " + setNumber);
		}
		return Optional.of(parts.results().stream()
				.filter(RebrickableSetPart::isUsable)
				.filter(part -> !part.isSpare())
				.toList());
	}

	public List<RebrickableTheme> listThemes() {
		RebrickableThemeList themes;
		try {
			// Rebrickable has about 500 themes, so one page holds them all.
			themes = client.listThemes(1000);
		} catch (RestClientException exception) {
			throw unavailable(exception);
		}
		if (themes == null || themes.results() == null) {
			throw new UnusableExternalDataException("Rebrickable returned an incomplete list of themes");
		}
		return themes.results().stream().filter(RebrickableTheme::isUsable).toList();
	}

	private static ExternalApiException unavailable(RestClientException cause) {
		return new ExternalApiException("Rebrickable is currently unavailable", cause);
	}
}

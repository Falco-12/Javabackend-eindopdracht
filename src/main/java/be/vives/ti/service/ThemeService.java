package be.vives.ti.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import be.vives.ti.client.RebrickableGateway;
import be.vives.ti.client.RebrickableTheme;
import be.vives.ti.dto.ThemeResponse;

@Service
public class ThemeService {

	private final RebrickableGateway rebrickable;

	public ThemeService(RebrickableGateway rebrickable) {
		this.rebrickable = rebrickable;
	}

	/** All themes by name; a subtheme is prefixed with the names of its parents. */
	public List<ThemeResponse> findAll() {
		Map<Integer, RebrickableTheme> themes = rebrickable.listThemes().stream()
				.collect(Collectors.toMap(RebrickableTheme::id, Function.identity()));
		return themes.values().stream()
				.map(theme -> new ThemeResponse(theme.id(), fullName(theme, themes)))
				.sorted(Comparator.comparing(ThemeResponse::name, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	private static String fullName(RebrickableTheme theme, Map<Integer, RebrickableTheme> themes) {
		RebrickableTheme parent = themes.get(theme.parentId());
		return parent == null ? theme.name() : fullName(parent, themes) + " › " + theme.name();
	}
}

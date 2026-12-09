package vives.be.Eindproject.java.backend.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange(accept = "application/json")
public interface RebrickableHttpClient {

	@GetExchange("/lego/sets/{setNumber}/")
	RebrickableSet getSet(@PathVariable String setNumber);

	@GetExchange("/lego/sets/")
	RebrickableSearchResult listSets(
			@RequestParam(name = "search", required = false) String search,
			@RequestParam(name = "theme_id", required = false) Integer themeId,
			@RequestParam(name = "min_year", required = false) Integer minYear,
			@RequestParam(name = "max_year", required = false) Integer maxYear,
			@RequestParam(name = "min_parts", required = false) Integer minParts,
			@RequestParam(name = "max_parts", required = false) Integer maxParts,
			@RequestParam(name = "ordering", required = false) String ordering,
			@RequestParam("page") int page,
			@RequestParam("page_size") int pageSize);

	@GetExchange("/lego/sets/{setNumber}/parts/")
	RebrickablePartList listParts(@PathVariable String setNumber, @RequestParam("page_size") int pageSize);

	@GetExchange("/lego/themes/")
	RebrickableThemeList listThemes(@RequestParam("page_size") int pageSize);
}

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
	RebrickableSearchResult searchSets(@RequestParam("search") String search,
			@RequestParam("page_size") int pageSize);
}

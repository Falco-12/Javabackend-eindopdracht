package vives.be.Eindproject.java.backend.client;

import java.util.List;

/** One page of sets; count is the total over all pages. */
public record RebrickableSearchResult(Integer count, List<RebrickableSet> results) {
}

package dk.stonemountain.wine.suggestion;

import java.util.List;

public record CollectionFetchResult(List<CollectionWineCandidate> wines, String fetchError) {
}

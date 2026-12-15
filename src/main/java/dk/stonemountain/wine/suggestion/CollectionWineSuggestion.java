package dk.stonemountain.wine.suggestion;

import jakarta.json.bind.annotation.JsonbProperty;

public record CollectionWineSuggestion(
    @JsonbProperty("wine-name")
    String wineName,
    @JsonbProperty("wine-id")
    Long wineId,
    String reason
) {
}

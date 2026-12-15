package dk.stonemountain.wine.suggestion;

import jakarta.json.bind.annotation.JsonbProperty;

public record WineSuggestionResponse(
    @JsonbProperty("collection-wine")
    CollectionWineSuggestion collectionWine,
    @JsonbProperty("wine-suggestion")
    ExternalWineSuggestion wineSuggestion
) {
}

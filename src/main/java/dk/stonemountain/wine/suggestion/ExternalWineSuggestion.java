package dk.stonemountain.wine.suggestion;

import jakarta.json.bind.annotation.JsonbProperty;

public record ExternalWineSuggestion(
    @JsonbProperty("wine-suggested")
    boolean wineSuggested,
    String wine,
    String reason
) {
}

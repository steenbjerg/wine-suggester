package dk.stonemountain.wine.suggestion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CollectionWineSuggestion(
    String nameOfWineInCollection,
    Long idOfWineInCollection,
    String reasonForWineInCollection
) {
}

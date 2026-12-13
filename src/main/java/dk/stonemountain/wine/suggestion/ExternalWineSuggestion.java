package dk.stonemountain.wine.suggestion;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalWineSuggestion(
    boolean wineSuggested,
    @JsonAlias("wineType") String wine,
    String reason
) {
}

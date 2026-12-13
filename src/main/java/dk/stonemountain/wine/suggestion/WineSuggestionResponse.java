package dk.stonemountain.wine.suggestion;

public record WineSuggestionResponse(
    boolean wineSuggested,
    String wine,
    String reason,
    String nameOfWineInCollection,
    Long idOfWineInCollection,
    String reasonForWineInCollection
) {
}

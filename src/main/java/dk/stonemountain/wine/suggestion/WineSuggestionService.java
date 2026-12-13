package dk.stonemountain.wine.suggestion;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class WineSuggestionService {
    private static final Logger LOG = LoggerFactory.getLogger(WineSuggestionService.class);

    @Inject
    WineSuggesterAgent externalAgent;

    @Inject
    CollectionWineSuggesterAgent collectionAgent;

    @Inject
    CollectionWineToolState collectionWineToolState;

    public WineSuggestionResponse suggestWineForDish(String dish, String wineType, String minPrice, String maxPrice) {
        ExternalWineSuggestion externalSuggestion = suggestExternalWine(dish, wineType, minPrice, maxPrice);
        CollectionWineSuggestion collectionSuggestion = suggestCollectionWine(dish, wineType, externalSuggestion);

        return new WineSuggestionResponse(
            externalSuggestion.wineSuggested(),
            externalSuggestion.wine(),
            defaultIfBlank(externalSuggestion.reason(), "No reliable external wine suggestion could be produced."),
            collectionSuggestion.nameOfWineInCollection(),
            collectionSuggestion.idOfWineInCollection(),
            defaultIfBlank(collectionSuggestion.reasonForWineInCollection(), "No collection wine was suggested.")
        );
    }

    private ExternalWineSuggestion suggestExternalWine(String dish, String wineType, String minPrice, String maxPrice) {
        try {
            ExternalWineSuggestion suggestion = externalAgent.suggestExternalWine(
                buildExternalRequest(dish, wineType, minPrice, maxPrice)
            );
            LOG.info("External suggestion: {}", suggestion);
            return sanitizeExternalSuggestion(suggestion);
        } catch (Exception e) {
            LOG.warn("Unable to generate external wine suggestion", e);
            return invalidExternalSuggestion("No reliable external wine suggestion could be produced because the external recommendation failed.");
        }
    }

    private CollectionWineSuggestion suggestCollectionWine(
        String dish,
        String wineType,
        ExternalWineSuggestion externalSuggestion
    ) {
        if (!externalSuggestion.wineSuggested() || isBlank(externalSuggestion.wine())) {
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because no reliable external wine style recommendation was available."
            );
        }

        try {
            collectionWineToolState.clear();
            CollectionWineSuggestion suggestion = collectionAgent.suggestCollectionWine(
                buildCollectionRequest(dish, wineType, externalSuggestion)
            );
            LOG.info("Collection suggestion: {}", suggestion);

            CollectionFetchResult collection = collectionWineToolState.lastFetchResult();
            LOG.info("Collection fetched via tool for validation: {}", collection);

            if (collection == null) {
                return new CollectionWineSuggestion(
                    null,
                    null,
                    "No collection wine was selected because the collection lookup tool was not used."
                );
            }

            if (collection.fetchError() != null) {
                return new CollectionWineSuggestion(null, null, collection.fetchError());
            }

            if (collection.wines().isEmpty()) {
                return new CollectionWineSuggestion(null, null, "The personal wine collection is empty.");
            }

            return sanitizeCollectionSuggestion(suggestion, collection.wines());
        } catch (Exception e) {
            LOG.warn("Unable to generate collection wine suggestion", e);
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because the collection recommendation failed."
            );
        }
    }

    private String buildExternalRequest(String dish, String wineType, String minPrice, String maxPrice) {
        return """
            dish: %s
            preferredWineColor: %s
            budgetMinDkk: %s
            budgetMaxDkk: %s
            Please suggest a general wine style only, not a specific bottle.
            """.formatted(dish, wineType, minPrice, maxPrice);
    }

    private String buildCollectionRequest(
        String dish,
        String wineType,
        ExternalWineSuggestion externalSuggestion
    ) {
        return """
            dish: %s
            preferredWineColor: %s
            externallyRecommendedWineStyle: %s
            reasonForExternalRecommendation: %s
            Use the collection tool to inspect the current available bottles before you answer.
            """.formatted(
            dish,
            wineType,
            externalSuggestion.wine(),
            externalSuggestion.reason()
        );
    }

    private ExternalWineSuggestion sanitizeExternalSuggestion(ExternalWineSuggestion suggestion) {
        if (suggestion == null) {
            return invalidExternalSuggestion(
                "No reliable external wine suggestion could be produced because the model returned no structured response."
            );
        }

        if (!suggestion.wineSuggested()) {
            return invalidExternalSuggestion(defaultIfBlank(suggestion.reason(), "No reliable external wine suggestion could be produced."));
        }

        if (isBlank(suggestion.wine())) {
            return invalidExternalSuggestion("The external wine suggestion was rejected because it did not include a wine style.");
        }

        if (containsUrl(suggestion.wine())) {
            return invalidExternalSuggestion("The external wine suggestion was rejected because it contained a URL instead of a wine type or style.");
        }

        return new ExternalWineSuggestion(
            true,
            suggestion.wine().trim(),
            defaultIfBlank(suggestion.reason(), "A matching wine style was suggested.")
        );
    }

    private CollectionWineSuggestion sanitizeCollectionSuggestion(
        CollectionWineSuggestion suggestion,
        List<CollectionWineCandidate> wines
    ) {
        if (suggestion == null) {
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because the AI returned no structured collection suggestion."
            );
        }

        if (suggestion.idOfWineInCollection() == null && isBlank(suggestion.nameOfWineInCollection())) {
            return new CollectionWineSuggestion(
                null,
                null,
                defaultIfBlank(
                    suggestion.reasonForWineInCollection(),
                    "No sufficiently close match to the recommended wine style was found in the collection."
                )
            );
        }

        CollectionWineCandidate selected = null;

        if (suggestion.idOfWineInCollection() != null) {
            selected = wines.stream()
                .filter(wine -> suggestion.idOfWineInCollection().equals(wine.id()))
                .findFirst()
                .orElse(null);
        }

        if (selected == null && !isBlank(suggestion.nameOfWineInCollection())) {
            selected = wines.stream()
                .filter(wine -> normalizeWineName(wine.name()).equals(normalizeWineName(suggestion.nameOfWineInCollection())))
                .findFirst()
                .orElse(null);
        }

        if (selected == null) {
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because the AI recommendation did not match any available bottle."
            );
        }

        return new CollectionWineSuggestion(
            selected.name(),
            selected.id(),
            defaultIfBlank(
                suggestion.reasonForWineInCollection(),
                "Selected from the available collection because it closely matches the recommended wine style."
            )
        );
    }

    private boolean containsUrl(String value) {
        if (value == null) {
            return false;
        }

        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.contains("http://") || normalized.contains("https://") || normalized.contains("www.");
    }

    private String normalizeWineName(String value) {
        if (value == null) {
            return "";
        }

        return value.toLowerCase(Locale.ROOT)
            .replaceAll("\\b(19|20)\\d{2}\\b", " ")
            .replaceAll("[^\\p{L}\\p{N}]+", " ")
            .trim()
            .replaceAll("\\s+", " ");
    }

    private ExternalWineSuggestion invalidExternalSuggestion(String reason) {
        return new ExternalWineSuggestion(false, null, reason);
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

package dk.stonemountain.wine.suggestion;

import dk.stonemountain.wine.suggestion.winestorage.WineDTO;
import dk.stonemountain.wine.suggestion.winestorage.WineStoreClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonReader;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.util.List;
import java.util.Locale;
import org.eclipse.microprofile.rest.client.inject.RestClient;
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
    @RestClient
    WineStoreClient wineStoreClient;

    public String suggestWineForDish(String dish, String wineType, String minPrice, String maxPrice) {
        CollectionFetchResult collection = fetchCollection();
        LOG.info("Collection: {}", collection);

        ExternalWineSuggestion externalSuggestion = suggestExternalWine(dish, wineType, minPrice, maxPrice);
        CollectionWineSuggestion collectionSuggestion = suggestCollectionWine(dish, wineType, externalSuggestion, collection);

        return buildResponseJson(externalSuggestion, collectionSuggestion);
    }

    private ExternalWineSuggestion suggestExternalWine(String dish, String wineType, String minPrice, String maxPrice) {
        try {
            String aiJson = externalAgent.suggestExternalWine(buildExternalRequest(dish, wineType, minPrice, maxPrice));
            LOG.info("External suggestion: {}", aiJson);
            ExternalWineSuggestion parsed = parseExternalSuggestion(aiJson);
            return sanitizeExternalSuggestion(parsed);
        } catch (Exception e) {
            LOG.warn("Unable to generate external wine suggestion", e);
            return invalidExternalSuggestion("No reliable external wine suggestion could be produced because the external recommendation failed.");
        }
    }

    private CollectionWineSuggestion suggestCollectionWine(
        String dish,
        String wineType,
        ExternalWineSuggestion externalSuggestion,
        CollectionFetchResult collection
    ) {
        if (collection.fetchError() != null) {
            return new CollectionWineSuggestion(null, null, collection.fetchError());
        }

        if (collection.wines().isEmpty()) {
            return new CollectionWineSuggestion(null, null, "The personal wine collection is empty.");
        }

        if (!externalSuggestion.wineSuggested() || isBlank(externalSuggestion.wine())) {
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because no reliable external wine style recommendation was available."
            );
        }

        try {
            String aiJson = collectionAgent.suggestCollectionWine(
                buildCollectionRequest(dish, wineType, externalSuggestion, collection.wines())
            );
            LOG.info("Collection suggestion: {}", aiJson);
            CollectionWineSuggestion parsed = parseCollectionSuggestion(aiJson);
            return sanitizeCollectionSuggestion(parsed, collection.wines());
        } catch (Exception e) {
            LOG.warn("Unable to generate collection wine suggestion", e);
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because the collection recommendation failed."
            );
        }
    }

    private CollectionFetchResult fetchCollection() {
        try {
            List<CollectionWineCandidate> wines = wineStoreClient.listWines().stream()
                .filter(wine -> wine.inStock() == null || wine.inStock() > 0)
                .map(CollectionWineCandidate::from)
                .toList();
            return new CollectionFetchResult(wines, null);
        } catch (Exception e) {
            LOG.warn("Unable to fetch personal wine collection", e);
            return new CollectionFetchResult(List.of(), "The personal wine collection is unavailable right now.");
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
        ExternalWineSuggestion externalSuggestion,
        List<CollectionWineCandidate> wines
    ) {
        String collectionLines = wines.stream()
            .map(CollectionWineCandidate::toPromptLine)
            .reduce((left, right) -> left + "\n" + right)
            .orElse("- no wines available");

        return """
            dish: %s
            preferredWineColor: %s
            externallyRecommendedWineStyle: %s
            reasonForExternalRecommendation: %s
            collection:
            %s
            """.formatted(
            dish,
            wineType,
            externalSuggestion.wine(),
            externalSuggestion.reason(),
            collectionLines
        );
    }

    private ExternalWineSuggestion parseExternalSuggestion(String aiJson) {
        try (JsonReader reader = Json.createReader(new StringReader(aiJson))) {
            JsonObject json = reader.readObject();
            return new ExternalWineSuggestion(
                getBoolean(json, "wineSuggested"),
                firstNonBlank(getNullableString(json, "wine"), getNullableString(json, "wineType")),
                defaultIfBlank(getNullableString(json, "reason"), "No reason was provided for the external wine suggestion.")
            );
        } catch (Exception e) {
            LOG.warn("Could not parse external wine suggestion: {}", aiJson, e);
            return invalidExternalSuggestion("No reliable external wine suggestion could be parsed from the model response.");
        }
    }

    private CollectionWineSuggestion parseCollectionSuggestion(String aiJson) {
        try (JsonReader reader = Json.createReader(new StringReader(aiJson))) {
            JsonObject json = reader.readObject();
            return new CollectionWineSuggestion(
                getNullableString(json, "nameOfWineInCollection"),
                getNullableLong(json, "idOfWineInCollection"),
                defaultIfBlank(getNullableString(json, "reasonForWineInCollection"), "No reason was provided for the collection wine suggestion.")
            );
        } catch (Exception e) {
            LOG.warn("Could not parse collection wine suggestion: {}", aiJson, e);
            return new CollectionWineSuggestion(
                null,
                null,
                "No collection wine was selected because the AI collection recommendation could not be parsed."
            );
        }
    }

    private ExternalWineSuggestion sanitizeExternalSuggestion(ExternalWineSuggestion suggestion) {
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
            defaultIfBlank(suggestion.reasonForWineInCollection(), "Selected from the available collection because it closely matches the recommended wine style.")
        );
    }

    private String buildResponseJson(ExternalWineSuggestion external, CollectionWineSuggestion collection) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
            .add("wineSuggested", external.wineSuggested())
            .add("reason", defaultIfBlank(external.reason(), "No reliable external wine suggestion could be produced."))
            .add("reasonForWineInCollection", defaultIfBlank(collection.reasonForWineInCollection(), "No collection wine was suggested."));

        addNullableString(builder, "wine", external.wine());
        addNullableString(builder, "nameOfWineInCollection", collection.nameOfWineInCollection());
        addNullableString(builder, "idOfWineInCollection", collection.idOfWineInCollection() == null ? null : collection.idOfWineInCollection().toString());

        return builder.build().toString();
    }

    private void addNullableString(JsonObjectBuilder builder, String fieldName, String value) {
        if (value == null) {
            builder.addNull(fieldName);
        } else {
            builder.add(fieldName, value);
        }
    }


    private boolean getBoolean(JsonObject json, String fieldName) {
        if (!json.containsKey(fieldName) || json.isNull(fieldName)) {
            return false;
        }

        JsonValue value = json.get(fieldName);
        return switch (value.getValueType()) {
            case TRUE -> true;
            case FALSE -> false;
            case STRING -> Boolean.parseBoolean(((JsonString) value).getString());
            default -> false;
        };
    }

    private String getNullableString(JsonObject json, String fieldName) {
        if (!json.containsKey(fieldName) || json.isNull(fieldName)) {
            return null;
        }

        JsonValue value = json.get(fieldName);
        return switch (value.getValueType()) {
            case STRING -> ((JsonString) value).getString();
            case NUMBER, TRUE, FALSE -> value.toString();
            default -> null;
        };
    }


    private Long getNullableLong(JsonObject json, String fieldName) {
        String value = getNullableString(json, fieldName);
        if (value == null) {
            return null;
        }

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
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

    private String firstNonBlank(String first, String second) {
        if (!isBlank(first)) {
            return first;
        }
        return isBlank(second) ? null : second;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record CollectionFetchResult(List<CollectionWineCandidate> wines, String fetchError) {
    }

    private record CollectionWineCandidate(
        Long id,
        String name,
        String type,
        Integer vintage,
        String country,
        String region,
        String grape,
        Double alcoholPercentage,
        Double priceDkk,
        Integer inStock,
        String note,
        Integer rating
    ) {
        private static CollectionWineCandidate from(WineDTO wine) {
            return new CollectionWineCandidate(
                wine.id(),
                wine.name(),
                wine.type() == null ? null : wine.type().getOpenApiValue(),
                wine.vintage(),
                wine.country() == null ? null : wine.country().getOpenApiValue(),
                wine.region(),
                wine.grape(),
                wine.alcoholPercentage(),
                wine.salePrice() == null ? null : wine.salePrice().cost(),
                wine.inStock(),
                wine.note(),
                wine.rating()
            );
        }

        private String toPromptLine() {
            return "- id=%s; name=%s; type=%s; vintage=%s; country=%s; region=%s; grape=%s; alcoholPercentage=%s; priceDkk=%s; inStock=%s; note=%s; rating=%s"
                .formatted(
                    format(id),
                    format(name),
                    format(type),
                    format(vintage),
                    format(country),
                    format(region),
                    format(grape),
                    format(alcoholPercentage),
                    format(priceDkk),
                    format(inStock),
                    format(note),
                    format(rating)
                );
        }

        private String format(Object value) {
            if (value == null) {
                return "unknown";
            }

            return value.toString()
                .replace("\r", " ")
                .replace("\n", " ")
                .replace(";", ",")
                .trim();
        }
    }

    private record ExternalWineSuggestion(
        boolean wineSuggested,
        String wine,
        String reason
    ) {
    }

    private record CollectionWineSuggestion(
        String nameOfWineInCollection,
        Long idOfWineInCollection,
        String reasonForWineInCollection
    ) {
    }
}

package dk.stonemountain.wine.suggestion;

import dk.stonemountain.wine.suggestion.winestorage.WineDTO;

public record CollectionWineCandidate(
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
    public static CollectionWineCandidate from(WineDTO wine) {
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
}

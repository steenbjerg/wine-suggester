package dk.stonemountain.wine.suggestion.winestorage;

import java.time.LocalDate;

public record WineDTO(
    WineTypeDTO type,
    Long id,
    String name,
    Integer vintage,
    CountryDTO country,
    String region,
    String grape,
    Double alcoholPercentage,
    String vendor,
    String vendorUrl,
    String vendorDescription,
    LocalDate purchaseDate,
    PriceDTO purchasePrice,
    PriceDTO salePrice,
    Integer inStock,
    String note,
    Integer rating
) {
    public static record PriceDTO(Double cost, Integer pieces) {
    }
}

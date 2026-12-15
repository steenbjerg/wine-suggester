package dk.stonemountain.wine.suggestion.winestorage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

class WineDtoJsonbTest {
    @Test
    void serializesEnumValuesUsingJsonbWireFormat() throws Exception {
        WineDTO dto = new WineDTO(
            WineTypeDTO.RED,
            42L,
            "Test Wine",
            2021,
            CountryDTO.ITALY,
            "Toscana",
            "Sangiovese",
            13.5,
            "Vendor",
            "https://example.com",
            "Description",
            LocalDate.of(2026, 12, 5),
            new WineDTO.PriceDTO(99.95, 6),
            new WineDTO.PriceDTO(349.95, 1),
            3,
            "Note",
            4
        );

        try (Jsonb jsonb = JsonbBuilder.create()) {
            String json = jsonb.toJson(dto);

            assertTrue(json.contains("\"type\":\"red\""));
            assertTrue(json.contains("\"country\":\"italy\""));
        }
    }

    @Test
    void deserializesEnumValuesUsingJsonbWireFormat() throws Exception {
        String json = """
            {
              "type": "red",
              "id": 42,
              "name": "Test Wine",
              "vintage": 2021,
              "country": "italy",
              "region": "Toscana",
              "grape": "Sangiovese",
              "alcoholPercentage": 13.5,
              "vendor": "Vendor",
              "vendorUrl": "https://example.com",
              "vendorDescription": "Description",
              "purchaseDate": "2026-12-05",
              "purchasePrice": { "cost": 99.95, "pieces": 6 },
              "salePrice": { "cost": 349.95, "pieces": 1 },
              "inStock": 3,
              "note": "Note",
              "rating": 4
            }
            """;

        try (Jsonb jsonb = JsonbBuilder.create()) {
            WineDTO dto = jsonb.fromJson(json, WineDTO.class);

            assertEquals(WineTypeDTO.RED, dto.type());
            assertEquals(CountryDTO.ITALY, dto.country());
        }
    }
}

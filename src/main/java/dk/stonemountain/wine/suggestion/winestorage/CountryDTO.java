package dk.stonemountain.wine.suggestion.winestorage;

import java.util.Arrays;
import java.util.Optional;

import jakarta.json.bind.annotation.JsonbTypeAdapter;

@JsonbTypeAdapter(CountryJsonbAdapter.class)
public enum CountryDTO {
    ITALY("italy"), FRANCE("france"), SPAIN("spain"), GERMANY("germany"), PORTUGAL("portugal"), CHILE("chile");

    private final String openApiValue;

    private CountryDTO(String openApiValue) {
        this.openApiValue = openApiValue;
    }

    public String getOpenApiValue() {
        return openApiValue;
    }

    public static Optional<CountryDTO> getByOpenApiValue(String type) {
        return Arrays.asList(values()).stream()
            .filter(t -> t.getOpenApiValue().equals(type))
            .findFirst();
    }

    public static CountryDTO fromOpenApiValue(String value) {
        return CountryDTO.getByOpenApiValue(value)
            .orElseThrow(() -> new IllegalArgumentException("unknown country " + value));
    }
};

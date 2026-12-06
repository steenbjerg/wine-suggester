package dk.stonemountain.wine.suggestion.winestorage;

import java.util.Arrays;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum WineTypeDTO {
    RED("red"),
    WHITE("white");

    private final String openApiValue;

    private WineTypeDTO(String openApiValue) {
        this.openApiValue = openApiValue;
    }

    @JsonValue
    public String getOpenApiValue() {
        return openApiValue;
    }

    public static Optional<WineTypeDTO> getByOpenApiValue(String type) {
        return Arrays.asList(values()).stream()
            .filter(t -> t.getOpenApiValue().equals(type))
            .findFirst();
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static WineTypeDTO fromOpenApiValue(String value) {
        return WineTypeDTO.getByOpenApiValue(value)
            .orElseThrow(() -> new IllegalArgumentException("unknown wine type value " + value));
    }
}

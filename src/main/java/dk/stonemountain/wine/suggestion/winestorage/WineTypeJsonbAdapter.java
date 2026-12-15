package dk.stonemountain.wine.suggestion.winestorage;

import jakarta.json.bind.adapter.JsonbAdapter;

public class WineTypeJsonbAdapter implements JsonbAdapter<WineTypeDTO, String> {
    @Override
    public String adaptToJson(WineTypeDTO obj) {
        return obj == null ? null : obj.getOpenApiValue();
    }

    @Override
    public WineTypeDTO adaptFromJson(String value) {
        return value == null ? null : WineTypeDTO.fromOpenApiValue(value);
    }
}

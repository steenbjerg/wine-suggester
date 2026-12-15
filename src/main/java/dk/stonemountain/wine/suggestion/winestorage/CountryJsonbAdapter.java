package dk.stonemountain.wine.suggestion.winestorage;

import jakarta.json.bind.adapter.JsonbAdapter;

public class CountryJsonbAdapter implements JsonbAdapter<CountryDTO, String> {
    @Override
    public String adaptToJson(CountryDTO obj) {
        return obj == null ? null : obj.getOpenApiValue();
    }

    @Override
    public CountryDTO adaptFromJson(String value) {
        return value == null ? null : CountryDTO.fromOpenApiValue(value);
    }
}

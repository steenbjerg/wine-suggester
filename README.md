# wine-suggester

A small project for suggesting wines for dishes and select wine from my internal wine storage.

## How to invoke

```{bash}
curl "http://localhost:9000/suggestion?dish=Albondigas%20da%20salsa&wine-type=red&max-price=100&min-price=50" | jq
curl "http://localhost:9000/suggestion?dish=spagetti%20med%20kødboller&wine-type=red&max-price=100&min-price=50" | jq
curl "http://localhost:9000/suggestion?dish=spagetti%20med%20laks&max-price=150&min-price=70&wine-type=white" | jq
```

Sample outcome

```json
{
  "wineSuggested": true,
  "wine": "a Chianti from Toscana based on Sangiovese",
  "reason": "Chianti, made primarily from Sangiovese, pairs well with spaghetti and meatballs due to its bright acidity and red fruit flavors, which complement the tomato sauce and meat. This style fits within your budget range.",
  "nameOfWineInCollection": "Chianti Colli Senesi Castello Romitorio",
  "idOfWineInCollection": 2,
  "reasonForWineInCollection": "This Chianti is made primarily from Sangiovese and is from the Toscana region, making it a perfect match for spaghetti and meatballs due to its bright acidity and red fruit flavors."
}
```

## JSON mapping

This application intentionally uses both JSON-B and Jackson, but at different boundaries:

- JAX-RS resources use JSON-B via `quarkus-rest-jsonb`
- The wine-store REST client uses JSON-B for request/response bodies
- LangChain4j structured AI mapping uses Jackson

This split exists because `quarkus-langchain4j-openai` brings Jackson-based REST client support transitively. When both JSON-B and Jackson client providers are present, the wine-store client can otherwise end up deserializing JSON with Jackson.

To keep the wine-store integration on JSON-B, `WineStoreClient` explicitly registers:

- `WineStoreJsonbClientMessageBodyReader`
- `WineStoreJsonbClientMessageBodyWriter`

The REST-facing enums `WineTypeDTO` and `CountryDTO` also use JSON-B adapters so the wire format stays lowercase, for example:

- `"type": "red"`
- `"country": "italy"`

The AI-facing records such as `ExternalWineSuggestion` and `CollectionWineSuggestion` remain Jackson-based on purpose, because that matches how LangChain4j performs structured JSON mapping.

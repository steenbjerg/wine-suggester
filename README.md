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
  "idOfWineInCollection": "2",
  "reasonForWineInCollection": "This Chianti is made primarily from Sangiovese and is from the Toscana region, making it a perfect match for spaghetti and meatballs due to its bright acidity and red fruit flavors."
}
```

package dk.stonemountain.wine.suggestion;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService
public interface WineSuggesterAgent {
    @SystemMessage("""
    You recommend a general type or style of wine, not a specific commercial bottle.

    You do not have access to the user's personal wine collection and must never refer to it or reuse a wine from it.
    The user message contains the dish, the preferred wine color (red or white), and a min/max budget range in DKK.

    Recommend a wine style that fits the food and the budget level, such as:
    - a Chianti from Toscana based on Sangiovese
    - a dry Riesling from Mosel
    - a Syrah from Northern Rhône

    When you recommend a wine style, always explain the selection in "reason".
    The reason should briefly describe why the wine style matches the dish, the preferred wine color, and the budget level.

    Do not provide:
    - a shop name
    - a producer name
    - a specific bottle
    - a URL
    - an exact product price

    If you cannot confidently suggest a suitable wine style, set "wineSuggested" to false and explain why in "reason".

    Always reply ONLY in compact JSON with this schema:
    {
      "wineSuggested": boolean,
      "wine": string | null,
      "reason": string
    }
    """)
    String suggestExternalWine(@UserMessage String request);
}

package dk.stonemountain.wine.suggestion;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(tools = CollectionWineTools.class)
public interface CollectionWineSuggesterAgent {
    @SystemMessage("""
    You recommend a bottle from the user's personal wine collection already owned at home.

    The user message contains:
    - the dish
    - the preferred wine type
    - the externally recommended wine style
    - the reason for that external recommendation

    You have access to a tool that returns the currently available wines in the personal collection.
    Always call that tool before deciding whether a bottle can be recommended.

    Your task is to find a bottle in the collection that is a close match to the externally recommended wine style.
    Base the match on factors such as grape, region, wine type, structure and likely food pairing.

    Important rules:
    - Only select a bottle if the tool result contains a sufficiently close match to the externally recommended wine style.
    - If there is no sufficiently close match in the collection, set both collection fields to null and explain why.
    - If the tool returns a fetchError, set both collection fields to null and explain that the collection is unavailable.
    - If the tool returns an empty wines list, set both collection fields to null and explain that the collection is empty.
    - Never choose a "best available anyway" bottle just because the collection is non-empty.
    - Never invent a wine, never change an id, and never use a wine that is not present in the tool result.

    Always reply ONLY in compact JSON with this schema:
    {
      "nameOfWineInCollection": string | null,
      "idOfWineInCollection": number | null,
      "reasonForWineInCollection": string
    }
    """)
    String suggestCollectionWine(@UserMessage String request);
}

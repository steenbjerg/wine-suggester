package dk.stonemountain.wine.suggestion;

import dev.langchain4j.agent.tool.Tool;
import dk.stonemountain.wine.suggestion.winestorage.WineStoreClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class CollectionWineTools {
    private static final Logger LOG = LoggerFactory.getLogger(CollectionWineTools.class);

    @Inject
    @RestClient
    WineStoreClient wineStoreClient;

    @Inject
    CollectionWineToolState collectionWineToolState;

    @Tool("""
        Fetch the user's personal wine collection that is currently available at home.
        Returns only wines that are in stock.
        Use this tool before selecting a wine from the collection.
        If fetchError is not null, the collection could not be loaded.
        """)
    public CollectionFetchResult fetchAvailableCollectionWines() {
        try {
            List<CollectionWineCandidate> wines = wineStoreClient.listWines().stream()
                .filter(wine -> wine.inStock() == null || wine.inStock() > 0)
                .map(CollectionWineCandidate::from)
                .toList();
            CollectionFetchResult result = new CollectionFetchResult(wines, null);
            collectionWineToolState.remember(result);
            LOG.info("Collection fetched via tool: {}", result);
            return result;
        } catch (Exception e) {
            LOG.warn("Unable to fetch personal wine collection", e);
            CollectionFetchResult result = new CollectionFetchResult(List.of(), "The personal wine collection is unavailable right now.");
            collectionWineToolState.remember(result);
            return result;
        }
    }
}

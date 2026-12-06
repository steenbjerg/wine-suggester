package dk.stonemountain.wine.suggestion;

import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class CollectionWineToolState {
    private CollectionFetchResult lastFetchResult;

    public CollectionFetchResult lastFetchResult() {
        return lastFetchResult;
    }

    public void remember(CollectionFetchResult fetchResult) {
        this.lastFetchResult = fetchResult;
    }

    public void clear() {
        this.lastFetchResult = null;
    }
}

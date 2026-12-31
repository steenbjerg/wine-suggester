package dk.stonemountain.wine.suggestion;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Path("/suggestion")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Suggestion", description = "Wine suggestion operations")
public class SuggestionResource {
    private static final Logger LOG = LoggerFactory.getLogger(SuggestionResource.class);

    public enum WineType { RED, WHITE, ROSE, CHAMPAGNE };

    @Inject
    WineSuggestionService suggestionService;

    @GET
    @Path("/")
    @Operation(
            summary = "Suggest a wine for a dish",
            description = "Returns a wine suggestion based on the dish, wine type, and price range."
    )
    @APIResponse(
            responseCode = "200",
            description = "Wine suggestion returned successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = WineSuggestionResponse.class)
            )
    )
    public WineSuggestionResponse suggest(
            @Parameter(description = "Dish to pair with wine", required = true)
            @NotNull @QueryParam("dish") String dish,
            @Parameter(description = "Preferred wine type", required = false)
            @QueryParam("wine-type") WineType type,
            @Parameter(description = "Maximum wine price", required = false)
            @QueryParam("max-price") BigDecimal maxPrice,
            @Parameter(description = "Minimum wine price", required = false)
            @QueryParam("min-price") BigDecimal minPrice) {
        LOG.trace("Invoked suggest for dist {} (type = {}, min price = {}, max price {})", dish, type, minPrice, maxPrice);
        return suggestionService.suggestWineForDish(dish, type, minPrice, maxPrice);
    }
}

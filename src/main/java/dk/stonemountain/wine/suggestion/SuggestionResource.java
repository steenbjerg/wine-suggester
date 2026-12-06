package dk.stonemountain.wine.suggestion;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/suggestion")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SuggestionResource {
    @Inject
    WineSuggestionService suggestionService;

    @GET
    @Path("/")
    public Response suggest(@NotNull @QueryParam("dish") String dish, @NotNull @QueryParam("wine-type") String type, @NotNull @QueryParam("max-price") String maxPrice, @NotNull @QueryParam("min-price") String minPrice) {
        String aiJson = suggestionService.suggestWineForDish(dish, type, minPrice, maxPrice);
        return Response.ok(aiJson).build();
    }
}

package dk.stonemountain.wine.suggestion.winestorage;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/test-jsonb-wines")
@RegisterRestClient(configKey = "test-jsonb-wine")
@RegisterProvider(WineStoreJsonbClientMessageBodyReader.class)
@RegisterProvider(WineStoreJsonbClientMessageBodyWriter.class)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TestWineStoreClient {
    @GET
    @Path("/{id}")
    WineDTO getWine(@PathParam("id") Long id);
}

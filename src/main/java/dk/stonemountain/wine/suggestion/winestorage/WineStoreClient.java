package dk.stonemountain.wine.suggestion.winestorage;

import java.io.IOException;
import java.util.List;

import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.client.ClientResponseContext;
import jakarta.ws.rs.client.ClientResponseFilter;
import jakarta.ws.rs.core.MediaType;

@Path("/wines")
@RegisterRestClient(configKey = "wine-store")
@RegisterProvider(WineStoreJsonbClientMessageBodyReader.class)
@RegisterProvider(WineStoreJsonbClientMessageBodyWriter.class)
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RegisterProvider(WineStoreClient.LoggingClientRequestFilter.class)
public interface WineStoreClient {
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    WineDTO getWine(@PathParam("id") Long id);

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/")
    List<WineDTO> listWines();

    class LoggingClientRequestFilter implements ClientRequestFilter, ClientResponseFilter {
        private static final Logger LOG = LoggerFactory.getLogger(LoggingClientRequestFilter.class.getName());

        @Override
        public void filter(jakarta.ws.rs.client.ClientRequestContext requestContext) {
            LOG.info("Request (method = {}): {}", requestContext.getMethod(), requestContext.getUri());
        }

        public void filter(ClientRequestContext requestContext, ClientResponseContext responseContext) throws IOException {
            var headers = responseContext.getHeaders().entrySet().stream()
                .map(h -> h.getKey() + ": " + h.getValue())
                .toList();

            if (responseContext.hasEntity()) {
                var entityStream = responseContext.getEntityStream();
                var entityBytes = entityStream.readAllBytes();
                responseContext.setEntityStream(new java.io.ByteArrayInputStream(entityBytes));
                LOG.info("Response, headers = {}, entity = {}", headers, new String(entityBytes, java.nio.charset.StandardCharsets.UTF_8));
            } else {
                LOG.info("Response, headers = {}, entity = <none>", headers);
            }
        }
    }
}

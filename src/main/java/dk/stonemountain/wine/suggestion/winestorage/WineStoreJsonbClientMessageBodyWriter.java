package dk.stonemountain.wine.suggestion.winestorage;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import org.jboss.resteasy.reactive.client.impl.RestClientRequestContext;
import org.jboss.resteasy.reactive.client.spi.ClientMessageBodyWriter;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;

@Dependent
@Priority(Priorities.USER)
@Produces(MediaType.APPLICATION_JSON)
public class WineStoreJsonbClientMessageBodyWriter implements ClientMessageBodyWriter<Object> {
    @Inject
    Jsonb jsonb;

    @Override
    public boolean isWriteable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return isJson(mediaType);
    }

    @Override
    public void writeTo(Object o, Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType,
            MultivaluedMap<String, Object> httpHeaders, OutputStream entityStream)
            throws IOException, WebApplicationException {
        jsonb.toJson(o, entityStream);
    }

    @Override
    public void writeTo(Object o, Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType,
            MultivaluedMap<String, Object> httpHeaders, OutputStream entityStream, RestClientRequestContext context)
            throws IOException, WebApplicationException {
        jsonb.toJson(o, entityStream);
    }

    private boolean isJson(MediaType mediaType) {
        return mediaType == null || mediaType.getSubtype().contains("json");
    }
}

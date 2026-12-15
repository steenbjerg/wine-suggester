package dk.stonemountain.wine.suggestion.winestorage;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import org.jboss.resteasy.reactive.client.impl.RestClientRequestContext;
import org.jboss.resteasy.reactive.client.spi.ClientMessageBodyReader;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;

@Dependent
@Priority(Priorities.USER)
@Consumes(MediaType.APPLICATION_JSON)
public class WineStoreJsonbClientMessageBodyReader implements ClientMessageBodyReader<Object> {
    @Inject
    Jsonb jsonb;

    @Override
    public boolean isReadable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return isJson(mediaType);
    }

    @Override
    public Object readFrom(Class<Object> type, Type genericType, Annotation[] annotations, MediaType mediaType,
            MultivaluedMap<String, String> httpHeaders, InputStream entityStream)
            throws IOException, WebApplicationException {
        return jsonb.fromJson(entityStream, genericType != null ? genericType : type);
    }

    @Override
    public Object readFrom(Class<Object> type, Type genericType, Annotation[] annotations, MediaType mediaType,
            MultivaluedMap<String, String> httpHeaders, InputStream entityStream, RestClientRequestContext context)
            throws IOException, WebApplicationException {
        return jsonb.fromJson(entityStream, genericType != null ? genericType : type);
    }

    private boolean isJson(MediaType mediaType) {
        return mediaType == null || mediaType.getSubtype().contains("json");
    }
}

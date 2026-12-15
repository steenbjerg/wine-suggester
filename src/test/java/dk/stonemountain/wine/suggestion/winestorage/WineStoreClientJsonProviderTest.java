package dk.stonemountain.wine.suggestion.winestorage;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
class WineStoreClientJsonProviderTest {
    @Inject
    @RestClient
    TestWineStoreClient client;

    @Test
    void rawHttpResponseUsesLowercaseJsonWireFormat() {
        given()
            .when().get("/test-jsonb-wines/42")
            .then()
            .statusCode(200)
            .body("type", is("red"))
            .body("country", is("italy"));
    }

    @Test
    void restClientReadsLowercaseEnumValues() {
        WineDTO dto = client.getWine(42L);

        assertEquals(WineTypeDTO.RED, dto.type());
        assertEquals(CountryDTO.ITALY, dto.country());
    }
}

package dk.stonemountain.wine.suggestion.winestorage;

import java.time.LocalDate;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/test-jsonb-wines")
public class TestWineResource {
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public WineDTO getWine(@PathParam("id") Long id) {
        return new WineDTO(
            WineTypeDTO.RED,
            id,
            "Test Wine",
            2021,
            CountryDTO.ITALY,
            "Toscana",
            "Sangiovese",
            13.5,
            "Vendor",
            "https://example.com",
            "Description",
            LocalDate.of(2026, 12, 5),
            new WineDTO.PriceDTO(99.95, 6),
            new WineDTO.PriceDTO(349.95, 1),
            3,
            "Note",
            4
        );
    }
}

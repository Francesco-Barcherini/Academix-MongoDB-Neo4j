package it.unipi.lsmsdb.academix.Components.Loader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unipi.lsmsdb.academix.DTO.VenueDTO;
import it.unipi.lsmsdb.academix.Service.VenueService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Profile("load")
@Component
public class VenueJsonLoader implements CommandLineRunner {

    @Autowired
    private final VenueService venueService;

    public VenueJsonLoader(VenueService venueService) {
        this.venueService = venueService;
    }

    @Override
    // main
    public void run(String... args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        InputStream inputStream = getClass().getResourceAsStream("/DataToLoad/venues_mongo.json");

        if (inputStream == null) {
            System.err.println("venues_mongo.json not found!");
            return;
        }
        int N = 1;
        List<VenueDTO> venues = mapper.readValue(inputStream, new TypeReference<>() {});
        for (VenueDTO dto : venues) {
            venueService.addVenue(dto);
            System.out.println("Inserted venue " + N + ": " + dto.getName());
            N++;
        }
    }

}

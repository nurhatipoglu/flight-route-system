package com.thy.flight.config;

import com.thy.flight.domain.Location;
import com.thy.flight.domain.Transportation;
import com.thy.flight.domain.TransportationType;
import com.thy.flight.repository.LocationRepository;
import com.thy.flight.repository.TransportationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedData(LocationRepository locationRepo,
                               TransportationRepository transportationRepo) {
        return args -> {
            if (locationRepo.count() > 0) {
                log.info("Seed data already present, skipping.");
                return;
            }

            log.info("Seeding initial data...");

            // --- Locations ---
            Location taksim = location("Taksim Square", "Turkey", "Istanbul", "CCTAK", 41.0370, 28.9850);
            Location kabatas = location("Kabatas Pier", "Turkey", "Istanbul", "CCKTB", 41.0327, 28.9949);
            Location ist = location("Istanbul Airport", "Turkey", "Istanbul", "IST", 41.2753, 28.7519);
            Location saw = location("Sabiha Gokcen Airport", "Turkey", "Istanbul", "SAW", 40.8986, 29.3092);
            Location lhr = location("London Heathrow Airport", "United Kingdom", "London", "LHR", 51.4700, -0.4543);
            Location lgw = location("London Gatwick Airport", "United Kingdom", "London", "LGW", 51.1537, -0.1821);
            Location wembley = location("Wembley Stadium", "United Kingdom", "London", "CCWMB", 51.5560, -0.2795);
            Location cdg = location("Paris Charles de Gaulle", "France", "Paris", "CDG", 49.0097, 2.5479);
            Location eiffel = location("Eiffel Tower", "France", "Paris", "CCPEF", 48.8584, 2.2945);
            Location jfk = location("New York JFK Airport", "United States", "New York", "JFK", 40.6413, -73.7781);
            Location manhattan = location("Manhattan - Times Square", "United States", "New York", "CCNYTS", 40.7580, -73.9855);

            locationRepo.saveAll(List.of(taksim, kabatas, ist, saw, lhr, lgw, wembley, cdg, eiffel, jfk, manhattan));

            // --- Transportations ---
            transportationRepo.saveAll(List.of(
                    // Transfers TO Istanbul airports
                    transportation(taksim, ist, TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(taksim, ist, TransportationType.SUBWAY, List.of(1, 2, 3, 4, 5)),
                    transportation(taksim, ist, TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(kabatas, ist, TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(taksim, saw, TransportationType.BUS, List.of(1, 2, 3, 4, 5)),
                    transportation(taksim, saw, TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7)),

                    // Flights FROM Istanbul
                    transportation(ist, lhr, TransportationType.FLIGHT, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(ist, lgw, TransportationType.FLIGHT, List.of(1, 3, 5)),
                    transportation(ist, cdg, TransportationType.FLIGHT, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(ist, jfk, TransportationType.FLIGHT, List.of(2, 4, 6)),
                    transportation(saw, lhr, TransportationType.FLIGHT, List.of(1, 3, 5, 7)),
                    transportation(saw, cdg, TransportationType.FLIGHT, List.of(2, 4, 6)),

                    // Transfers FROM London airports
                    transportation(lhr, wembley, TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(lhr, wembley, TransportationType.BUS, List.of(1, 2, 3, 4, 5)),
                    transportation(lhr, wembley, TransportationType.SUBWAY, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(lgw, wembley, TransportationType.BUS, List.of(1, 2, 3, 4, 5)),
                    transportation(lgw, wembley, TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7)),

                    // Transfers FROM Paris
                    transportation(cdg, eiffel, TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(cdg, eiffel, TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7)),

                    // Transfers FROM New York
                    transportation(jfk, manhattan, TransportationType.SUBWAY, List.of(1, 2, 3, 4, 5, 6, 7)),
                    transportation(jfk, manhattan, TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7))
            ));

            log.info("Seed data inserted: {} locations, {} transportations",
                    locationRepo.count(), transportationRepo.count());
        };
    }

    private static Location location(String name, String country, String city,
                                     String code, double lat, double lng) {
        Location l = new Location();
        l.setName(name);
        l.setCountry(country);
        l.setCity(city);
        l.setLocationCode(code);
        l.setLatitude(lat);
        l.setLongitude(lng);
        return l;
    }

    private static Transportation transportation(Location origin, Location dest,
                                                  TransportationType type, List<Integer> days) {
        Transportation t = new Transportation();
        t.setOriginLocation(origin);
        t.setDestinationLocation(dest);
        t.setTransportationType(type);
        t.setOperatingDays(days);
        return t;
    }
}

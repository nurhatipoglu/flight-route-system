package com.thy.flight.config;

import com.thy.flight.domain.Location;
import com.thy.flight.domain.Transportation;
import com.thy.flight.repository.LocationRepository;
import com.thy.flight.repository.TransportationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private TransportationRepository transportationRepository;

    @Captor
    private ArgumentCaptor<List<Location>> locationListCaptor;

    private final DataInitializer dataInitializer = new DataInitializer();

    @Test
    void seedData_emptyDb_insertsLocations() throws Exception {
        when(locationRepository.count()).thenReturn(0L);
        when(locationRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        CommandLineRunner runner = dataInitializer.seedData(locationRepository, transportationRepository);
        runner.run();

        verify(locationRepository).saveAll(locationListCaptor.capture());
        List<Location> locations = locationListCaptor.getValue();
        assertThat(locations).hasSize(11);

        List<String> codes = locations.stream().map(Location::getLocationCode).toList();
        assertThat(codes).contains("IST", "SAW", "LHR", "LGW", "CDG", "JFK");
    }

    @Test
    void seedData_existingData_skipsSeeding() throws Exception {
        when(locationRepository.count()).thenReturn(5L);

        CommandLineRunner runner = dataInitializer.seedData(locationRepository, transportationRepository);
        runner.run();

        verify(locationRepository, never()).saveAll(any());
        verify(transportationRepository, never()).save(any());
    }

    @Test
    void seedData_locationsHaveValidCoordinates() throws Exception {
        when(locationRepository.count()).thenReturn(0L);
        when(locationRepository.saveAll(any())).thenAnswer(inv -> inv.getArgument(0));

        CommandLineRunner runner = dataInitializer.seedData(locationRepository, transportationRepository);
        runner.run();

        verify(locationRepository).saveAll(locationListCaptor.capture());
        List<Location> locations = locationListCaptor.getValue();

        for (Location loc : locations) {
            assertThat(loc.getLatitude()).isBetween(-90.0, 90.0);
            assertThat(loc.getLongitude()).isBetween(-180.0, 180.0);
            assertThat(loc.getName()).isNotBlank();
            assertThat(loc.getCountry()).isNotBlank();
            assertThat(loc.getCity()).isNotBlank();
            assertThat(loc.getLocationCode()).isNotBlank();
        }
    }
}

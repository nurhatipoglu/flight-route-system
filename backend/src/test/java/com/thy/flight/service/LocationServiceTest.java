package com.thy.flight.service;

import com.thy.flight.domain.Location;
import com.thy.flight.repository.LocationRepository;
import com.thy.flight.web.dto.LocationDto;
import com.thy.flight.web.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private LocationService locationService;

    private Location istanbul;
    private Location london;

    @BeforeEach
    void setUp() {
        istanbul = new Location(1L, "Istanbul Airport", "Turkey", "Istanbul", "IST", 41.2753, 28.7519);
        london = new Location(2L, "London Heathrow", "UK", "London", "LHR", 51.4700, -0.4543);
    }

    @Test
    void findAll_returnsAllLocations() {
        when(locationRepository.findAll()).thenReturn(List.of(istanbul, london));

        List<LocationDto> result = locationService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Istanbul Airport");
        assertThat(result.get(0).locationCode()).isEqualTo("IST");
        assertThat(result.get(1).name()).isEqualTo("London Heathrow");
    }

    @Test
    void findAll_emptyList_returnsEmpty() {
        when(locationRepository.findAll()).thenReturn(List.of());

        List<LocationDto> result = locationService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_existing_returnsDto() {
        when(locationRepository.findById(1L)).thenReturn(Optional.of(istanbul));

        LocationDto result = locationService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Istanbul Airport");
        assertThat(result.country()).isEqualTo("Turkey");
        assertThat(result.city()).isEqualTo("Istanbul");
        assertThat(result.locationCode()).isEqualTo("IST");
        assertThat(result.latitude()).isEqualTo(41.2753);
        assertThat(result.longitude()).isEqualTo(28.7519);
    }

    @Test
    void findById_nonExisting_throwsResourceNotFound() {
        when(locationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> locationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Location not found: 99");
    }

    @Test
    void create_savesAndReturnsDto() {
        LocationDto input = new LocationDto(null, "Paris CDG", "France", "Paris", "CDG", 49.0097, 2.5479);
        Location saved = new Location(3L, "Paris CDG", "France", "Paris", "CDG", 49.0097, 2.5479);

        when(locationRepository.save(any(Location.class))).thenReturn(saved);

        LocationDto result = locationService.create(input);

        assertThat(result.id()).isEqualTo(3L);
        assertThat(result.name()).isEqualTo("Paris CDG");
        assertThat(result.locationCode()).isEqualTo("CDG");
        verify(locationRepository).save(any(Location.class));
    }

    @Test
    void update_existing_updatesAndReturnsDto() {
        LocationDto updateDto = new LocationDto(null, "Istanbul Sabiha", "Turkey", "Istanbul", "SAW", 40.8986, 29.3092);
        Location updated = new Location(1L, "Istanbul Sabiha", "Turkey", "Istanbul", "SAW", 40.8986, 29.3092);

        when(locationRepository.findById(1L)).thenReturn(Optional.of(istanbul));
        when(locationRepository.save(any(Location.class))).thenReturn(updated);

        LocationDto result = locationService.update(1L, updateDto);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Istanbul Sabiha");
        assertThat(result.locationCode()).isEqualTo("SAW");
    }

    @Test
    void update_nonExisting_throwsResourceNotFound() {
        LocationDto dto = new LocationDto(null, "X", "X", "X", "XX", 0.0, 0.0);
        when(locationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> locationService.update(99L, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Location not found: 99");
    }

    @Test
    void delete_existing_deletesSuccessfully() {
        when(locationRepository.existsById(1L)).thenReturn(true);

        locationService.delete(1L);

        verify(locationRepository).deleteById(1L);
    }

    @Test
    void delete_nonExisting_throwsResourceNotFound() {
        when(locationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> locationService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Location not found: 99");

        verify(locationRepository, never()).deleteById(any());
    }
}

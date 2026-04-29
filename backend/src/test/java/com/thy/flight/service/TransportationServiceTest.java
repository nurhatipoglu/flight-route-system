package com.thy.flight.service;

import com.thy.flight.domain.Location;
import com.thy.flight.domain.Transportation;
import com.thy.flight.domain.TransportationType;
import com.thy.flight.repository.LocationRepository;
import com.thy.flight.repository.TransportationRepository;
import com.thy.flight.web.dto.TransportationDto;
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
class TransportationServiceTest {

    @Mock
    private TransportationRepository transportationRepository;

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private TransportationService transportationService;

    private Location istanbul;
    private Location london;
    private Transportation flight;

    @BeforeEach
    void setUp() {
        istanbul = new Location(1L, "Istanbul Airport", "Turkey", "Istanbul", "IST", 41.2753, 28.7519);
        london = new Location(2L, "London Heathrow", "UK", "London", "LHR", 51.4700, -0.4543);
        flight = new Transportation(1L, istanbul, london, TransportationType.FLIGHT, List.of(1, 3, 5));
    }

    @Test
    void findAll_returnsAllTransportations() {
        Transportation bus = new Transportation(2L, istanbul, london, TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));
        when(transportationRepository.findAll()).thenReturn(List.of(flight, bus));

        List<TransportationDto> result = transportationService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(result.get(0).originLocationId()).isEqualTo(1L);
        assertThat(result.get(0).destinationLocationId()).isEqualTo(2L);
        assertThat(result.get(0).originLocationName()).isEqualTo("Istanbul Airport");
        assertThat(result.get(0).originLocationCode()).isEqualTo("IST");
        assertThat(result.get(0).destinationLocationName()).isEqualTo("London Heathrow");
        assertThat(result.get(0).destinationLocationCode()).isEqualTo("LHR");
        assertThat(result.get(1).transportationType()).isEqualTo(TransportationType.BUS);
    }

    @Test
    void findAll_empty_returnsEmpty() {
        when(transportationRepository.findAll()).thenReturn(List.of());

        List<TransportationDto> result = transportationService.findAll();

        assertThat(result).isEmpty();
    }

    @Test
    void findById_existing_returnsDto() {
        when(transportationRepository.findById(1L)).thenReturn(Optional.of(flight));

        TransportationDto result = transportationService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(result.operatingDays()).containsExactly(1, 3, 5);
    }

    @Test
    void findById_nonExisting_throwsResourceNotFound() {
        when(transportationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transportationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transportation not found: 99");
    }

    @Test
    void create_validLocations_savesAndReturns() {
        TransportationDto input = new TransportationDto(
                null, 1L, 2L, null, null, null, null,
                TransportationType.FLIGHT, List.of(1, 3, 5));

        when(locationRepository.findById(1L)).thenReturn(Optional.of(istanbul));
        when(locationRepository.findById(2L)).thenReturn(Optional.of(london));
        when(transportationRepository.save(any(Transportation.class))).thenReturn(flight);

        TransportationDto result = transportationService.create(input);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.transportationType()).isEqualTo(TransportationType.FLIGHT);
        verify(transportationRepository).save(any(Transportation.class));
    }

    @Test
    void create_originNotFound_throwsResourceNotFound() {
        TransportationDto input = new TransportationDto(
                null, 99L, 2L, null, null, null, null,
                TransportationType.BUS, List.of(1, 2, 3));

        when(locationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transportationService.create(input))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Origin location not found: 99");
    }

    @Test
    void create_destinationNotFound_throwsResourceNotFound() {
        TransportationDto input = new TransportationDto(
                null, 1L, 99L, null, null, null, null,
                TransportationType.BUS, List.of(1, 2, 3));

        when(locationRepository.findById(1L)).thenReturn(Optional.of(istanbul));
        when(locationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transportationService.create(input))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Destination location not found: 99");
    }

    @Test
    void update_existing_updatesAndReturns() {
        TransportationDto updateDto = new TransportationDto(
                null, 1L, 2L, null, null, null, null,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));

        Transportation updated = new Transportation(1L, istanbul, london, TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(locationRepository.findById(1L)).thenReturn(Optional.of(istanbul));
        when(locationRepository.findById(2L)).thenReturn(Optional.of(london));
        when(transportationRepository.save(any(Transportation.class))).thenReturn(updated);

        TransportationDto result = transportationService.update(1L, updateDto);

        assertThat(result.transportationType()).isEqualTo(TransportationType.BUS);
        assertThat(result.operatingDays()).hasSize(7);
    }

    @Test
    void update_nonExisting_throwsResourceNotFound() {
        TransportationDto dto = new TransportationDto(
                null, 1L, 2L, null, null, null, null,
                TransportationType.BUS, List.of(1));

        when(transportationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transportationService.update(99L, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transportation not found: 99");
    }

    @Test
    void delete_existing_deletesSuccessfully() {
        when(transportationRepository.existsById(1L)).thenReturn(true);

        transportationService.delete(1L);

        verify(transportationRepository).deleteById(1L);
    }

    @Test
    void delete_nonExisting_throwsResourceNotFound() {
        when(transportationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> transportationService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transportation not found: 99");

        verify(transportationRepository, never()).deleteById(any());
    }
}

package com.thy.flight.web.controller;

import com.thy.flight.service.LocationService;
import com.thy.flight.web.dto.LocationDto;
import com.thy.flight.web.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationControllerTest {

    @Mock
    private LocationService locationService;

    @InjectMocks
    private LocationController locationController;

    private final LocationDto istanbul = new LocationDto(
            1L, "Istanbul Airport", "Turkey", "Istanbul", "IST", 41.2753, 28.7519);

    private final LocationDto london = new LocationDto(
            2L, "London Heathrow", "UK", "London", "LHR", 51.4700, -0.4543);

    @Test
    void getAll_returnsOkWithLocations() {
        when(locationService.findAll()).thenReturn(List.of(istanbul, london));

        ResponseEntity<List<LocationDto>> response = locationController.getAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).name()).isEqualTo("Istanbul Airport");
        assertThat(response.getBody().get(1).name()).isEqualTo("London Heathrow");
    }

    @Test
    void getAll_empty_returnsOkWithEmptyList() {
        when(locationService.findAll()).thenReturn(List.of());

        ResponseEntity<List<LocationDto>> response = locationController.getAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void getById_existing_returnsOkWithLocation() {
        when(locationService.findById(1L)).thenReturn(istanbul);

        ResponseEntity<LocationDto> response = locationController.getById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(1L);
        assertThat(response.getBody().name()).isEqualTo("Istanbul Airport");
        assertThat(response.getBody().locationCode()).isEqualTo("IST");
    }

    @Test
    void getById_nonExisting_throwsResourceNotFound() {
        when(locationService.findById(99L)).thenThrow(new ResourceNotFoundException("Location not found: 99"));

        assertThatThrownBy(() -> locationController.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Location not found: 99");
    }

    @Test
    void create_returnsCreatedWithDto() {
        LocationDto input = new LocationDto(null, "Paris CDG", "France", "Paris", "CDG", 49.0097, 2.5479);
        LocationDto created = new LocationDto(3L, "Paris CDG", "France", "Paris", "CDG", 49.0097, 2.5479);

        when(locationService.create(any(LocationDto.class))).thenReturn(created);

        ResponseEntity<LocationDto> response = locationController.create(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(3L);
        assertThat(response.getBody().name()).isEqualTo("Paris CDG");
        verify(locationService).create(any(LocationDto.class));
    }

    @Test
    void update_returnsOkWithUpdatedDto() {
        LocationDto updateDto = new LocationDto(null, "Istanbul Sabiha", "Turkey", "Istanbul", "SAW", 40.8986, 29.3092);
        LocationDto updated = new LocationDto(1L, "Istanbul Sabiha", "Turkey", "Istanbul", "SAW", 40.8986, 29.3092);

        when(locationService.update(eq(1L), any(LocationDto.class))).thenReturn(updated);

        ResponseEntity<LocationDto> response = locationController.update(1L, updateDto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().name()).isEqualTo("Istanbul Sabiha");
        assertThat(response.getBody().locationCode()).isEqualTo("SAW");
    }

    @Test
    void update_nonExisting_throwsResourceNotFound() {
        LocationDto dto = new LocationDto(null, "X", "X", "X", "XX", 0.0, 0.0);
        when(locationService.update(eq(99L), any(LocationDto.class)))
                .thenThrow(new ResourceNotFoundException("Location not found: 99"));

        assertThatThrownBy(() -> locationController.update(99L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_returnsNoContent() {
        doNothing().when(locationService).delete(1L);

        ResponseEntity<Void> response = locationController.delete(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(locationService).delete(1L);
    }

    @Test
    void delete_nonExisting_throwsResourceNotFound() {
        doThrow(new ResourceNotFoundException("Location not found: 99"))
                .when(locationService).delete(99L);

        assertThatThrownBy(() -> locationController.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

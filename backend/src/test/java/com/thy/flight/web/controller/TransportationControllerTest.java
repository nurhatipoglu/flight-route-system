package com.thy.flight.web.controller;

import com.thy.flight.domain.TransportationType;
import com.thy.flight.service.TransportationService;
import com.thy.flight.web.dto.TransportationDto;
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
class TransportationControllerTest {

    @Mock
    private TransportationService transportationService;

    @InjectMocks
    private TransportationController transportationController;

    private final TransportationDto flight = new TransportationDto(
            1L, 1L, 2L, "Istanbul Airport", "IST",
            "London Heathrow", "LHR",
            TransportationType.FLIGHT, List.of(1, 3, 5));

    private final TransportationDto bus = new TransportationDto(
            2L, 1L, 2L, "Istanbul Airport", "IST",
            "London Heathrow", "LHR",
            TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));

    @Test
    void getAll_returnsOkWithTransportations() {
        when(transportationService.findAll()).thenReturn(List.of(flight, bus));

        ResponseEntity<List<TransportationDto>> response = transportationController.getAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().get(0).transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(response.getBody().get(1).transportationType()).isEqualTo(TransportationType.BUS);
    }

    @Test
    void getAll_empty_returnsOkWithEmptyList() {
        when(transportationService.findAll()).thenReturn(List.of());

        ResponseEntity<List<TransportationDto>> response = transportationController.getAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void getById_existing_returnsOkWithTransportation() {
        when(transportationService.findById(1L)).thenReturn(flight);

        ResponseEntity<TransportationDto> response = transportationController.getById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(1L);
        assertThat(response.getBody().transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(response.getBody().operatingDays()).containsExactly(1, 3, 5);
    }

    @Test
    void getById_nonExisting_throwsResourceNotFound() {
        when(transportationService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Transportation not found: 99"));

        assertThatThrownBy(() -> transportationController.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transportation not found: 99");
    }

    @Test
    void create_returnsCreatedWithDto() {
        TransportationDto input = new TransportationDto(
                null, 1L, 2L, null, null, null, null,
                TransportationType.SUBWAY, List.of(1, 2, 3, 4, 5));

        TransportationDto created = new TransportationDto(
                3L, 1L, 2L, "Istanbul Airport", "IST",
                "London Heathrow", "LHR",
                TransportationType.SUBWAY, List.of(1, 2, 3, 4, 5));

        when(transportationService.create(any(TransportationDto.class))).thenReturn(created);

        ResponseEntity<TransportationDto> response = transportationController.create(input);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(3L);
        assertThat(response.getBody().transportationType()).isEqualTo(TransportationType.SUBWAY);
        verify(transportationService).create(any(TransportationDto.class));
    }

    @Test
    void update_returnsOkWithUpdatedDto() {
        TransportationDto updateDto = new TransportationDto(
                null, 1L, 2L, null, null, null, null,
                TransportationType.UBER, List.of(6, 7));

        TransportationDto updated = new TransportationDto(
                1L, 1L, 2L, "Istanbul Airport", "IST",
                "London Heathrow", "LHR",
                TransportationType.UBER, List.of(6, 7));

        when(transportationService.update(eq(1L), any(TransportationDto.class))).thenReturn(updated);

        ResponseEntity<TransportationDto> response = transportationController.update(1L, updateDto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().transportationType()).isEqualTo(TransportationType.UBER);
        assertThat(response.getBody().operatingDays()).containsExactly(6, 7);
    }

    @Test
    void update_nonExisting_throwsResourceNotFound() {
        TransportationDto dto = new TransportationDto(
                null, 1L, 2L, null, null, null, null,
                TransportationType.BUS, List.of(1));

        when(transportationService.update(eq(99L), any(TransportationDto.class)))
                .thenThrow(new ResourceNotFoundException("Transportation not found: 99"));

        assertThatThrownBy(() -> transportationController.update(99L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_returnsNoContent() {
        doNothing().when(transportationService).delete(1L);

        ResponseEntity<Void> response = transportationController.delete(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(transportationService).delete(1L);
    }

    @Test
    void delete_nonExisting_throwsResourceNotFound() {
        doThrow(new ResourceNotFoundException("Transportation not found: 99"))
                .when(transportationService).delete(99L);

        assertThatThrownBy(() -> transportationController.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

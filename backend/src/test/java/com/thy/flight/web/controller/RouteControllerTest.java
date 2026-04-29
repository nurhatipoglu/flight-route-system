package com.thy.flight.web.controller;

import com.thy.flight.domain.TransportationType;
import com.thy.flight.service.RouteService;
import com.thy.flight.web.dto.LocationDto;
import com.thy.flight.web.dto.RouteDto;
import com.thy.flight.web.dto.RouteSegmentDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteControllerTest {

    @Mock
    private RouteService routeService;

    @InjectMocks
    private RouteController routeController;

    private final LocationDto ist = new LocationDto(1L, "Istanbul Airport", "Turkey", "Istanbul", "IST", 41.2753, 28.7519);
    private final LocationDto lhr = new LocationDto(2L, "London Heathrow", "UK", "London", "LHR", 51.4700, -0.4543);

    @Test
    void search_validParams_returnsRoutes() {
        RouteSegmentDto segment = new RouteSegmentDto(ist, lhr, TransportationType.FLIGHT, 1);
        RouteDto route = new RouteDto(List.of(segment));

        when(routeService.findRoutes(1L, 2L, LocalDate.of(2025, 3, 12)))
                .thenReturn(List.of(route));

        ResponseEntity<List<RouteDto>> response = routeController.search(1L, 2L, LocalDate.of(2025, 3, 12));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).legs()).hasSize(1);
        assertThat(response.getBody().get(0).legs().get(0).transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(response.getBody().get(0).legs().get(0).order()).isEqualTo(1);
    }

    @Test
    void search_noRoutes_returnsEmptyList() {
        when(routeService.findRoutes(1L, 2L, LocalDate.of(2025, 3, 11)))
                .thenReturn(List.of());

        ResponseEntity<List<RouteDto>> response = routeController.search(1L, 2L, LocalDate.of(2025, 3, 11));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void search_multiLegRoute_returnsCorrectStructure() {
        LocationDto taksim = new LocationDto(3L, "Taksim Square", "Turkey", "Istanbul", "CCIST", 41.0370, 28.9850);

        RouteSegmentDto leg1 = new RouteSegmentDto(taksim, ist, TransportationType.BUS, 1);
        RouteSegmentDto leg2 = new RouteSegmentDto(ist, lhr, TransportationType.FLIGHT, 2);
        RouteDto route = new RouteDto(List.of(leg1, leg2));

        when(routeService.findRoutes(3L, 2L, LocalDate.of(2025, 3, 12)))
                .thenReturn(List.of(route));

        ResponseEntity<List<RouteDto>> response = routeController.search(3L, 2L, LocalDate.of(2025, 3, 12));

        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).legs()).hasSize(2);
        assertThat(response.getBody().get(0).legs().get(0).transportationType()).isEqualTo(TransportationType.BUS);
        assertThat(response.getBody().get(0).legs().get(1).transportationType()).isEqualTo(TransportationType.FLIGHT);
    }

    @Test
    void search_multipleRoutes_returnsAll() {
        RouteSegmentDto seg1 = new RouteSegmentDto(ist, lhr, TransportationType.FLIGHT, 1);
        RouteDto route1 = new RouteDto(List.of(seg1));

        LocationDto taksim = new LocationDto(3L, "Taksim", "Turkey", "Istanbul", "CCIST", 41.0370, 28.9850);
        RouteSegmentDto seg2a = new RouteSegmentDto(taksim, ist, TransportationType.BUS, 1);
        RouteSegmentDto seg2b = new RouteSegmentDto(ist, lhr, TransportationType.FLIGHT, 2);
        RouteDto route2 = new RouteDto(List.of(seg2a, seg2b));

        when(routeService.findRoutes(1L, 2L, LocalDate.of(2025, 3, 12)))
                .thenReturn(List.of(route1, route2));

        ResponseEntity<List<RouteDto>> response = routeController.search(1L, 2L, LocalDate.of(2025, 3, 12));

        assertThat(response.getBody()).hasSize(2);
    }
}

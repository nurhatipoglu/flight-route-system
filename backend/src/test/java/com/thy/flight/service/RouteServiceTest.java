package com.thy.flight.service;

import com.thy.flight.domain.Location;
import com.thy.flight.domain.Transportation;
import com.thy.flight.domain.TransportationType;
import com.thy.flight.repository.TransportationRepository;
import com.thy.flight.web.dto.RouteDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private TransportationRepository transportationRepository;

    @InjectMocks
    private RouteService routeService;

    private Location taksim;
    private Location istanbulAirport;
    private Location heathrow;
    private Location wembley;

    @BeforeEach
    void setUp() {
        taksim = loc(1L, "Taksim Square", "Turkey", "Istanbul", "CCIST",
                41.0370, 28.9850);
        istanbulAirport = loc(2L, "Istanbul Airport", "Turkey", "Istanbul", "IST",
                41.2753, 28.7519);
        heathrow = loc(3L, "London Heathrow", "UK", "London", "LHR",
                51.4700, -0.4543);
        wembley = loc(4L, "Wembley Stadium", "UK", "London", "CCWMB",
                51.5560, -0.2795);
    }

    @Test
    void directFlight_returnsOneRoute() {
        // IST -> LHR flight on Wednesday (day 3)
        Transportation flight = transport(1L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 3, 5));

        when(transportationRepository.findAll()).thenReturn(List.of(flight));

        // Wednesday March 12, 2025 is a Wednesday (day 3)
        List<RouteDto> routes = routeService.findRoutes(2L, 3L, LocalDate.of(2025, 3, 12));

        assertThat(routes).hasSize(1);
        assertThat(routes.get(0).legs()).hasSize(1);
        assertThat(routes.get(0).legs().get(0).transportationType()).isEqualTo(TransportationType.FLIGHT);
    }

    @Test
    void beforeFlightTransfer_returnsRoute() {
        // BUS: Taksim -> IST airport
        Transportation bus = transport(1L, taksim, istanbulAirport,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));
        // FLIGHT: IST -> LHR
        Transportation flight = transport(2L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 3, 5));

        when(transportationRepository.findAll()).thenReturn(List.of(bus, flight));

        List<RouteDto> routes = routeService.findRoutes(1L, 3L, LocalDate.of(2025, 3, 12));

        assertThat(routes).hasSize(1);
        assertThat(routes.get(0).legs()).hasSize(2);
        assertThat(routes.get(0).legs().get(0).transportationType()).isEqualTo(TransportationType.BUS);
        assertThat(routes.get(0).legs().get(1).transportationType()).isEqualTo(TransportationType.FLIGHT);
    }

    @Test
    void afterFlightTransfer_returnsRoute() {
        // FLIGHT: IST -> LHR
        Transportation flight = transport(1L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 3, 5));
        // UBER: LHR -> Wembley
        Transportation uber = transport(2L, heathrow, wembley,
                TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findAll()).thenReturn(List.of(flight, uber));

        List<RouteDto> routes = routeService.findRoutes(2L, 4L, LocalDate.of(2025, 3, 12));

        assertThat(routes).hasSize(1);
        assertThat(routes.get(0).legs()).hasSize(2);
        assertThat(routes.get(0).legs().get(0).transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(routes.get(0).legs().get(1).transportationType()).isEqualTo(TransportationType.UBER);
    }

    @Test
    void fullRoute_beforeFlightAfter() {
        // BUS: Taksim -> IST
        Transportation bus = transport(1L, taksim, istanbulAirport,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));
        // FLIGHT: IST -> LHR
        Transportation flight = transport(2L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 3, 5));
        // UBER: LHR -> Wembley
        Transportation uber = transport(3L, heathrow, wembley,
                TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findAll()).thenReturn(List.of(bus, flight, uber));

        List<RouteDto> routes = routeService.findRoutes(1L, 4L, LocalDate.of(2025, 3, 12));

        assertThat(routes).hasSize(1);
        assertThat(routes.get(0).legs()).hasSize(3);
        assertThat(routes.get(0).legs().get(0).transportationType()).isEqualTo(TransportationType.BUS);
        assertThat(routes.get(0).legs().get(1).transportationType()).isEqualTo(TransportationType.FLIGHT);
        assertThat(routes.get(0).legs().get(2).transportationType()).isEqualTo(TransportationType.UBER);
    }

    @Test
    void multipleTransferOptions_returnSeparateRoutes() {
        // UBER: Taksim -> IST
        Transportation uber1 = transport(1L, taksim, istanbulAirport,
                TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7));
        // SUBWAY: Taksim -> IST
        Transportation subway = transport(2L, taksim, istanbulAirport,
                TransportationType.SUBWAY, List.of(1, 2, 3, 4, 5, 6, 7));
        // FLIGHT: IST -> LHR
        Transportation flight = transport(3L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 3, 5));
        // BUS: LHR -> Wembley
        Transportation bus = transport(4L, heathrow, wembley,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));
        // UBER: LHR -> Wembley
        Transportation uber2 = transport(5L, heathrow, wembley,
                TransportationType.UBER, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findAll()).thenReturn(List.of(uber1, subway, flight, bus, uber2));

        List<RouteDto> routes = routeService.findRoutes(1L, 4L, LocalDate.of(2025, 3, 12));

        // 2 before options x 2 after options = 4 routes
        assertThat(routes).hasSize(4);
    }

    @Test
    void operatingDay_filtersUnavailableTransportations() {
        // Flight operates only Mon, Wed, Fri (1,3,5)
        Transportation flight = transport(1L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 3, 5));

        when(transportationRepository.findAll()).thenReturn(List.of(flight));

        // Tuesday March 11, 2025 → day 2 → flight not available
        List<RouteDto> routes = routeService.findRoutes(2L, 3L, LocalDate.of(2025, 3, 11));

        assertThat(routes).isEmpty();
    }

    @Test
    void noFlightAmongTransportations_returnsEmpty() {
        // Only BUS from Taksim to IST — no flight exists
        Transportation bus = transport(1L, taksim, istanbulAirport,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findAll()).thenReturn(List.of(bus));

        List<RouteDto> routes = routeService.findRoutes(1L, 2L, LocalDate.of(2025, 3, 12));

        assertThat(routes).isEmpty();
    }

    @Test
    void disconnectedTransportations_returnsEmpty() {
        // BUS: Taksim -> IST
        Transportation bus = transport(1L, taksim, istanbulAirport,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5, 6, 7));
        // FLIGHT: LHR -> Wembley (wrong direction, origin doesn't match bus dest)
        Transportation flight = transport(2L, heathrow, wembley,
                TransportationType.FLIGHT, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findAll()).thenReturn(List.of(bus, flight));

        // Taksim -> Wembley: bus goes to IST but flight starts from LHR — not connected
        List<RouteDto> routes = routeService.findRoutes(1L, 4L, LocalDate.of(2025, 3, 12));

        assertThat(routes).isEmpty();
    }

    @Test
    void transferUnavailableOnDate_routeExcluded() {
        // BUS operates only weekdays
        Transportation bus = transport(1L, taksim, istanbulAirport,
                TransportationType.BUS, List.of(1, 2, 3, 4, 5));
        // FLIGHT operates every day
        Transportation flight = transport(2L, istanbulAirport, heathrow,
                TransportationType.FLIGHT, List.of(1, 2, 3, 4, 5, 6, 7));

        when(transportationRepository.findAll()).thenReturn(List.of(bus, flight));

        // Saturday March 15, 2025 → day 6 → bus not available
        List<RouteDto> routes = routeService.findRoutes(1L, 3L, LocalDate.of(2025, 3, 15));

        // No before-transfer+flight route because bus is unavailable on Saturday.
        // No direct flight from Taksim to LHR either.
        assertThat(routes).isEmpty();
    }

    // --- helpers ---

    private static Location loc(Long id, String name, String country, String city,
                                String code, Double lat, Double lng) {
        return new Location(id, name, country, city, code, lat, lng);
    }

    private static Transportation transport(Long id, Location origin, Location dest,
                                            TransportationType type, List<Integer> days) {
        return new Transportation(id, origin, dest, type, days);
    }
}

package com.thy.flight.service;

import com.thy.flight.domain.Location;
import com.thy.flight.domain.Transportation;
import com.thy.flight.domain.TransportationType;
import com.thy.flight.repository.TransportationRepository;
import com.thy.flight.web.dto.LocationDto;
import com.thy.flight.web.dto.RouteDto;
import com.thy.flight.web.dto.RouteSegmentDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RouteService {

    private final TransportationRepository transportationRepository;

    public RouteService(TransportationRepository transportationRepository) {
        this.transportationRepository = transportationRepository;
    }

    /**
     * Finds all valid routes from origin to destination on a given date.
     * Valid route patterns (max 3 segments, exactly 1 FLIGHT):
     *   FLIGHT
     *   nonFlight -> FLIGHT
     *   FLIGHT -> nonFlight
     *   nonFlight -> FLIGHT -> nonFlight
     */
    @Cacheable(value = "routes", key = "#originId + '_' + #destinationId + '_' + #date.toString()")
    @Transactional(readOnly = true)
    public List<RouteDto> findRoutes(Long originId, Long destinationId, LocalDate date) {
        int dayOfWeek = date.getDayOfWeek().getValue(); // 1=Monday … 7=Sunday

        List<Transportation> available = transportationRepository.findAll().stream()
                .filter(t -> t.getOperatingDays() != null && t.getOperatingDays().contains(dayOfWeek))
                .toList();

        List<Transportation> flights = available.stream()
                .filter(t -> t.getTransportationType() == TransportationType.FLIGHT)
                .toList();

        List<Transportation> nonFlights = available.stream()
                .filter(t -> t.getTransportationType() != TransportationType.FLIGHT)
                .toList();

        Map<Long, List<Transportation>> nonFlightsByOrigin = nonFlights.stream()
                .collect(Collectors.groupingBy(t -> t.getOriginLocation().getId()));

        List<RouteDto> routes = new ArrayList<>();

        for (Transportation flight : flights) {
            Long flightOriginId = flight.getOriginLocation().getId();
            Long flightDestId = flight.getDestinationLocation().getId();

            boolean directBefore = flightOriginId.equals(originId);
            boolean directAfter = flightDestId.equals(destinationId);

            List<Transportation> beforeTransfers = nonFlightsByOrigin
                    .getOrDefault(originId, List.of()).stream()
                    .filter(t -> t.getDestinationLocation().getId().equals(flightOriginId))
                    .toList();

            List<Transportation> afterTransfers = nonFlightsByOrigin
                    .getOrDefault(flightDestId, List.of()).stream()
                    .filter(t -> t.getDestinationLocation().getId().equals(destinationId))
                    .toList();

            // Pattern: FLIGHT only
            if (directBefore && directAfter) {
                routes.add(new RouteDto(List.of(toSegment(flight, 1))));
            }

            // Pattern: nonFlight -> FLIGHT
            if (directAfter) {
                for (Transportation before : beforeTransfers) {
                    routes.add(new RouteDto(List.of(toSegment(before, 1), toSegment(flight, 2))));
                }
            }

            // Pattern: FLIGHT -> nonFlight
            if (directBefore) {
                for (Transportation after : afterTransfers) {
                    routes.add(new RouteDto(List.of(toSegment(flight, 1), toSegment(after, 2))));
                }
            }

            // Pattern: nonFlight -> FLIGHT -> nonFlight
            for (Transportation before : beforeTransfers) {
                for (Transportation after : afterTransfers) {
                    routes.add(new RouteDto(List.of(
                            toSegment(before, 1), toSegment(flight, 2), toSegment(after, 3))));
                }
            }
        }

        return routes;
    }

    private RouteSegmentDto toSegment(Transportation t, int order) {
        return new RouteSegmentDto(
                toLocationDto(t.getOriginLocation()),
                toLocationDto(t.getDestinationLocation()),
                t.getTransportationType(),
                order
        );
    }

    private LocationDto toLocationDto(Location l) {
        return new LocationDto(l.getId(), l.getName(), l.getCountry(), l.getCity(),
                l.getLocationCode(), l.getLatitude(), l.getLongitude());
    }
}

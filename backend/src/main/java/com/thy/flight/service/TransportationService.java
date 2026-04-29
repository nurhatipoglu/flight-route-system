package com.thy.flight.service;

import com.thy.flight.domain.Location;
import com.thy.flight.domain.Transportation;
import com.thy.flight.repository.LocationRepository;
import com.thy.flight.repository.TransportationRepository;
import com.thy.flight.web.dto.TransportationDto;
import com.thy.flight.web.exception.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransportationService {

    private final TransportationRepository transportationRepository;
    private final LocationRepository locationRepository;

    public TransportationService(TransportationRepository transportationRepository,
                                 LocationRepository locationRepository) {
        this.transportationRepository = transportationRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<TransportationDto> findAll() {
        return transportationRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransportationDto findById(Long id) {
        return transportationRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Transportation not found: " + id));
    }

    @CacheEvict(value = "routes", allEntries = true)
    @Transactional
    public TransportationDto create(TransportationDto dto) {
        Transportation t = new Transportation();
        mapDtoToEntity(t, dto);
        return toDto(transportationRepository.save(t));
    }

    @CacheEvict(value = "routes", allEntries = true)
    @Transactional
    public TransportationDto update(Long id, TransportationDto dto) {
        Transportation t = transportationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transportation not found: " + id));
        mapDtoToEntity(t, dto);
        return toDto(transportationRepository.save(t));
    }

    @CacheEvict(value = "routes", allEntries = true)
    @Transactional
    public void delete(Long id) {
        if (!transportationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Transportation not found: " + id);
        }
        transportationRepository.deleteById(id);
    }

    private void mapDtoToEntity(Transportation t, TransportationDto dto) {
        Location origin = locationRepository.findById(dto.originLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Origin location not found: " + dto.originLocationId()));
        Location destination = locationRepository.findById(dto.destinationLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination location not found: " + dto.destinationLocationId()));

        t.setOriginLocation(origin);
        t.setDestinationLocation(destination);
        t.setTransportationType(dto.transportationType());
        t.setOperatingDays(dto.operatingDays());
    }

    private TransportationDto toDto(Transportation t) {
        return new TransportationDto(
                t.getId(),
                t.getOriginLocation().getId(),
                t.getDestinationLocation().getId(),
                t.getOriginLocation().getName(),
                t.getOriginLocation().getLocationCode(),
                t.getDestinationLocation().getName(),
                t.getDestinationLocation().getLocationCode(),
                t.getTransportationType(),
                t.getOperatingDays()
        );
    }
}

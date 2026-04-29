package com.thy.flight.service;

import com.thy.flight.domain.Location;
import com.thy.flight.repository.LocationRepository;
import com.thy.flight.web.dto.LocationDto;
import com.thy.flight.web.exception.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Cacheable("locations")
    @Transactional(readOnly = true)
    public List<LocationDto> findAll() {
        return locationRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public LocationDto findById(Long id) {
        return locationRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + id));
    }

    @CacheEvict(value = {"locations", "routes"}, allEntries = true)
    @Transactional
    public LocationDto create(LocationDto dto) {
        Location location = toEntity(new Location(), dto);
        return toDto(locationRepository.save(location));
    }

    @CacheEvict(value = {"locations", "routes"}, allEntries = true)
    @Transactional
    public LocationDto update(Long id, LocationDto dto) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + id));
        toEntity(location, dto);
        return toDto(locationRepository.save(location));
    }

    @CacheEvict(value = {"locations", "routes"}, allEntries = true)
    @Transactional
    public void delete(Long id) {
        if (!locationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Location not found: " + id);
        }
        locationRepository.deleteById(id);
    }

    private LocationDto toDto(Location l) {
        return new LocationDto(l.getId(), l.getName(), l.getCountry(), l.getCity(),
                l.getLocationCode(), l.getLatitude(), l.getLongitude());
    }

    private Location toEntity(Location l, LocationDto d) {
        l.setName(d.name());
        l.setCountry(d.country());
        l.setCity(d.city());
        l.setLocationCode(d.locationCode());
        l.setLatitude(d.latitude());
        l.setLongitude(d.longitude());
        return l;
    }
}

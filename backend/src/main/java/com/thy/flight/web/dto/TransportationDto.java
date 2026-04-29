package com.thy.flight.web.dto;

import com.thy.flight.domain.TransportationType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

public record TransportationDto(
        Long id,
        @NotNull Long originLocationId,
        @NotNull Long destinationLocationId,
        String originLocationName,
        String originLocationCode,
        String destinationLocationName,
        String destinationLocationCode,
        @NotNull TransportationType transportationType,
        @NotEmpty List<Integer> operatingDays
) implements Serializable {}

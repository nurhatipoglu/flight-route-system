package com.thy.flight.web.dto;

import com.thy.flight.domain.TransportationType;
import java.io.Serializable;

public record RouteSegmentDto(
        LocationDto originLocation,
        LocationDto destinationLocation,
        TransportationType transportationType,
        int order
) implements Serializable {}

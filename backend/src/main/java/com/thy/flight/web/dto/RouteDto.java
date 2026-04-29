package com.thy.flight.web.dto;

import java.io.Serializable;
import java.util.List;

public record RouteDto(
        List<RouteSegmentDto> legs
) implements Serializable {}

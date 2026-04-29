package com.thy.flight.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

public record LocationDto(
        Long id,
        @NotBlank String name,
        @NotBlank String country,
        @NotBlank String city,
        @NotBlank @Size(min = 2, max = 10) String locationCode,
        Double latitude,
        Double longitude
) implements Serializable {}

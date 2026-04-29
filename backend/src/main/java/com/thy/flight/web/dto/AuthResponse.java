package com.thy.flight.web.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {}

package com.thy.flight.web.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_returnsCorrectStatusAndBody() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Location not found: 42");

        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo(404);
        assertThat(response.getBody().get("error")).isEqualTo("Not Found");
        assertThat(response.getBody().get("message")).isEqualTo("Location not found: 42");
        assertThat(response.getBody().get("timestamp")).isNotNull();
    }

    @Test
    void handleBadRequest_returnsCorrectStatusAndBody() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid parameter value");

        ResponseEntity<Map<String, Object>> response = handler.handleBadRequest(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo(400);
        assertThat(response.getBody().get("error")).isEqualTo("Bad Request");
        assertThat(response.getBody().get("message")).isEqualTo("Invalid parameter value");
    }

    @Test
    void handleNotFound_bodyContainsAllRequiredKeys() {
        ResourceNotFoundException ex = new ResourceNotFoundException("test");

        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex);

        assertThat(response.getBody()).containsKeys("timestamp", "status", "error", "message");
    }

    @Test
    void handleBadRequest_bodyContainsAllRequiredKeys() {
        IllegalArgumentException ex = new IllegalArgumentException("test");

        ResponseEntity<Map<String, Object>> response = handler.handleBadRequest(ex);

        assertThat(response.getBody()).containsKeys("timestamp", "status", "error", "message");
    }
}

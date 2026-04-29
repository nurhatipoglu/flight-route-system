package com.thy.flight.web.controller;

import com.thy.flight.service.TransportationService;
import com.thy.flight.web.dto.TransportationDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transportations")
public class TransportationController {

    private final TransportationService transportationService;

    public TransportationController(TransportationService transportationService) {
        this.transportationService = transportationService;
    }

    @GetMapping
    public ResponseEntity<List<TransportationDto>> getAll() {
        return ResponseEntity.ok(transportationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransportationDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transportationService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TransportationDto> create(@Valid @RequestBody TransportationDto dto) {
        return new ResponseEntity<>(transportationService.create(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransportationDto> update(@PathVariable Long id, @Valid @RequestBody TransportationDto dto) {
        return ResponseEntity.ok(transportationService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        transportationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

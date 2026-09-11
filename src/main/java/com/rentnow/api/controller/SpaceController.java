package com.rentnow.api.controller;

import com.rentnow.api.dto.BookingDto;
import com.rentnow.api.model.Complex;
import com.rentnow.api.model.Space;
import com.rentnow.api.service.ComplexService;
import com.rentnow.api.service.SpaceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/spaces")
@CrossOrigin(origins = "*")
public class SpaceController {

    private final SpaceService spaceService;
    private final ComplexService complexService;

    public SpaceController(SpaceService spaceService, ComplexService complexService) {
        this.spaceService = spaceService;
        this.complexService = complexService;
    }

    @GetMapping("/complex/{complexId}")
    public ResponseEntity<List<Space>> getByComplex(@PathVariable UUID complexId) {
        return ResponseEntity.ok(spaceService.getSpacesByComplex(complexId));
    }

    @GetMapping("/complex/{complexId}/types")
    public ResponseEntity<List<String>> getSpaceTypes(@PathVariable UUID complexId) {
        return ResponseEntity.ok(spaceService.getSpaceTypesByComplex(complexId));
    }

    @GetMapping("/complex/{complexId}/slots")
    public ResponseEntity<List<BookingDto.AvailableSlotDto>> getAvailableSlots(
            @PathVariable UUID complexId,
            @RequestParam(required = false) String spaceType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "1") int durationHours
    ) {
        return ResponseEntity.ok(spaceService.getAvailableSlots(complexId, spaceType, date, durationHours));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return spaceService.getSpaceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createSpace(@RequestBody Map<String, Object> body) {
        UUID complexId = UUID.fromString((String) body.get("complexId"));
        Complex complex = complexService.getComplexById(complexId)
                .orElseThrow(() -> new IllegalArgumentException("Complex not found"));

        Space space = new Space();
        space.setComplex(complex);
        space.setName((String) body.get("name"));
        space.setDescription((String) body.get("description"));
        space.setSpaceType((String) body.get("spaceType"));
        space.setPrice(((Number) body.get("price")).doubleValue());
        if (body.containsKey("status")) space.setStatus((String) body.get("status"));
        if (body.containsKey("photos")) space.setPhotos((String) body.get("photos"));

        return ResponseEntity.ok(spaceService.saveSpace(space));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSpace(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        Space space = spaceService.getSpaceById(id)
                .orElseThrow(() -> new IllegalArgumentException("Space not found"));

        if (body.containsKey("name")) space.setName((String) body.get("name"));
        if (body.containsKey("description")) space.setDescription((String) body.get("description"));
        if (body.containsKey("spaceType")) space.setSpaceType((String) body.get("spaceType"));
        if (body.containsKey("price")) space.setPrice(((Number) body.get("price")).doubleValue());
        if (body.containsKey("status")) space.setStatus((String) body.get("status"));
        if (body.containsKey("photos")) space.setPhotos((String) body.get("photos"));

        return ResponseEntity.ok(spaceService.saveSpace(space));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSpace(@PathVariable UUID id) {
        spaceService.deleteSpace(id);
        return ResponseEntity.ok(Map.of("status", "OK", "message", "Space deleted successfully"));
    }
}

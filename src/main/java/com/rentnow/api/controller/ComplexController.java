package com.rentnow.api.controller;

import com.rentnow.api.model.Complex;
import com.rentnow.api.model.User;
import com.rentnow.api.service.ComplexService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/complexes")
@CrossOrigin(origins = "*")
public class ComplexController {

    private final ComplexService complexService;

    public ComplexController(ComplexService complexService) {
        this.complexService = complexService;
    }

    @GetMapping
    public ResponseEntity<List<Complex>> getAll(
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String spaceType
    ) {
        if (province != null || city != null || spaceType != null) {
            return ResponseEntity.ok(complexService.filterComplexes(province, city, spaceType));
        }
        return ResponseEntity.ok(complexService.getAllEnabledComplexes());
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<Complex>> getNearby(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(required = false, defaultValue = "25000") Double radius
    ) {
        return ResponseEntity.ok(complexService.getNearbyComplexes(lat, lng, radius));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return complexService.getComplexById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/my-complexes")
    public ResponseEntity<?> getMyComplexes(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        return ResponseEntity.ok(complexService.getComplexesByOwner(user.getId()));
    }

    @PostMapping
    public ResponseEntity<Complex> createComplex(@RequestBody Complex complex, Authentication authentication) {
        User owner = (authentication != null && authentication.getPrincipal() instanceof User u) ? u : null;
        return ResponseEntity.ok(complexService.saveComplex(complex, owner));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Complex> updateComplex(@PathVariable UUID id, @RequestBody Complex complex, Authentication authentication) {
        complex.setId(id);
        User owner = (authentication != null && authentication.getPrincipal() instanceof User u) ? u : null;
        return ResponseEntity.ok(complexService.saveComplex(complex, owner));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComplex(@PathVariable UUID id) {
        complexService.deleteComplex(id);
        return ResponseEntity.ok(Map.of("status", "OK", "message", "Complex deleted successfully"));
    }
}

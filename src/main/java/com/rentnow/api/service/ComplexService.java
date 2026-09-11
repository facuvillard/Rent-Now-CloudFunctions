package com.rentnow.api.service;

import com.rentnow.api.model.Complex;
import com.rentnow.api.model.Space;
import com.rentnow.api.model.User;
import com.rentnow.api.repository.ComplexRepository;
import com.rentnow.api.repository.SpaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ComplexService {

    private final ComplexRepository complexRepository;
    private final SpaceRepository spaceRepository;

    public ComplexService(ComplexRepository complexRepository, SpaceRepository spaceRepository) {
        this.complexRepository = complexRepository;
        this.spaceRepository = spaceRepository;
    }

    public List<Complex> getAllEnabledComplexes() {
        return complexRepository.findByIsEnabledTrue();
    }

    public List<Complex> getNearbyComplexes(Double lat, Double lng, Double radiusInMeters) {
        if (lat == null || lng == null) {
            return getAllEnabledComplexes();
        }
        double radius = (radiusInMeters != null && radiusInMeters > 0) ? radiusInMeters : 25000.0;
        List<Complex> nearby = complexRepository.findNearbyComplexes(lat, lng, radius);
        if (nearby == null || nearby.isEmpty()) {
            return getAllEnabledComplexes(); // Fallback so map is never completely blank
        }
        return nearby;
    }

    public Optional<Complex> getComplexById(UUID id) {
        return complexRepository.findById(id);
    }

    public List<Complex> getComplexesByOwner(UUID ownerId) {
        return complexRepository.findByOwnerId(ownerId);
    }

    public List<Complex> filterComplexes(String province, String city, String spaceType) {
        List<Complex> list;
        if (province != null && !province.isBlank() && city != null && !city.isBlank()) {
            list = complexRepository.findByIsEnabledTrueAndProvinceIgnoreCaseAndCityIgnoreCase(province.trim(), city.trim());
        } else if (city != null && !city.isBlank()) {
            list = complexRepository.findByIsEnabledTrueAndCityIgnoreCase(city.trim());
        } else {
            list = complexRepository.findByIsEnabledTrue();
        }

        if (spaceType != null && !spaceType.isBlank() && !spaceType.equalsIgnoreCase("Todos") && !spaceType.equalsIgnoreCase("All")) {
            list = list.stream().filter(complex -> {
                List<Space> spaces = spaceRepository.findByComplexIdAndSpaceTypeAndIsEnabledTrue(complex.getId(), spaceType.trim());
                return spaces != null && !spaces.isEmpty();
            }).collect(Collectors.toList());
        }

        return list;
    }

    @Transactional
    public Complex saveComplex(Complex complex, User owner) {
        if (owner != null) {
            complex.getOwners().add(owner);
        }
        return complexRepository.save(complex);
    }

    @Transactional
    public void deleteComplex(UUID id) {
        complexRepository.deleteById(id);
    }
}

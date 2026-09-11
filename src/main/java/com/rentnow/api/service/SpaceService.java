package com.rentnow.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentnow.api.dto.BookingDto;
import com.rentnow.api.model.Booking;
import com.rentnow.api.model.Complex;
import com.rentnow.api.model.Space;
import com.rentnow.api.repository.BookingRepository;
import com.rentnow.api.repository.ComplexRepository;
import com.rentnow.api.repository.SpaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SpaceService {

    private final SpaceRepository spaceRepository;
    private final ComplexRepository complexRepository;
    private final BookingRepository bookingRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SpaceService(SpaceRepository spaceRepository, ComplexRepository complexRepository, BookingRepository bookingRepository) {
        this.spaceRepository = spaceRepository;
        this.complexRepository = complexRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Space> getSpacesByComplex(UUID complexId) {
        return spaceRepository.findByComplexIdAndIsEnabledTrue(complexId);
    }

    public List<String> getSpaceTypesByComplex(UUID complexId) {
        return spaceRepository.findDistinctSpaceTypesByComplexId(complexId);
    }

    public Optional<Space> getSpaceById(UUID id) {
        return spaceRepository.findById(id);
    }

    @Transactional
    public Space saveSpace(Space space) {
        return spaceRepository.save(space);
    }

    @Transactional
    public void deleteSpace(UUID id) {
        spaceRepository.deleteById(id);
    }

    /**
     * Calculates free time slots and spaces for a given day, spaceType, and duration.
     * Replaces getFreeHorariosAndEspacios from Firebase Cloud Functions.
     */
    public List<BookingDto.AvailableSlotDto> getAvailableSlots(UUID complexId, String spaceType, LocalDate date, int durationHours) {
        List<Space> spaces = (spaceType == null || spaceType.isBlank() || spaceType.equalsIgnoreCase("Todos") || spaceType.equalsIgnoreCase("All"))
                ? spaceRepository.findByComplexIdAndIsEnabledTrue(complexId)
                : spaceRepository.findByComplexIdAndSpaceTypeAndIsEnabledTrue(complexId, spaceType);

        if (spaces.isEmpty()) {
            return Collections.emptyList();
        }

        Complex complex = complexRepository.findById(complexId).orElse(null);
        if (complex == null) {
            return Collections.emptyList();
        }

        LocalTime openTime = LocalTime.of(8, 0);
        LocalTime closeTime = LocalTime.of(23, 0);

        // Parse complex schedules if available
        if (complex.getSchedules() != null && !complex.getSchedules().isBlank()) {
            try {
                JsonNode schedulesNode = objectMapper.readTree(complex.getSchedules());
                String dayOfWeekName = getSpanishDayName(date.getDayOfWeek().getValue());
                JsonNode dayNode = schedulesNode.get(dayOfWeekName);
                if (dayNode != null && dayNode.has("abre") && dayNode.get("abre").asBoolean()) {
                    if (dayNode.has("desde")) openTime = LocalTime.parse(dayNode.get("desde").asText());
                    if (dayNode.has("hasta")) {
                        String hastaStr = dayNode.get("hasta").asText();
                        closeTime = hastaStr.equals("00:00") ? LocalTime.of(23, 59) : LocalTime.parse(hastaStr);
                    }
                }
            } catch (Exception ignored) {}
        }

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        List<BookingDto.AvailableSlotDto> slots = new ArrayList<>();
        LocalTime current = openTime;

        while (current.plusHours(durationHours).isBefore(closeTime) || current.plusHours(durationHours).equals(closeTime)) {
            LocalTime slotStart = current;
            LocalTime slotEnd = current.plusHours(durationHours);

            List<UUID> freeSpaceIds = new ArrayList<>();
            for (Space space : spaces) {
                List<Booking> collisions = bookingRepository.findCollidingBookings(
                        space.getId(),
                        date,
                        date.atTime(slotStart),
                        date.atTime(slotEnd)
                );
                if (collisions.isEmpty()) {
                    freeSpaceIds.add(space.getId());
                }
            }

            slots.add(new BookingDto.AvailableSlotDto(
                    slotStart.format(timeFormatter),
                    slotEnd.format(timeFormatter),
                    freeSpaceIds
            ));

            current = current.plusHours(1); // Standard 1 hour stepping
        }

        return slots;
    }

    private String getSpanishDayName(int dayOfWeek) {
        return switch (dayOfWeek) {
            case 1 -> "Lunes";
            case 2 -> "Martes";
            case 3 -> "Miercoles";
            case 4 -> "Jueves";
            case 5 -> "Viernes";
            case 6 -> "Sabado";
            case 7 -> "Domingo";
            default -> "Lunes";
        };
    }
}

package com.rentnow.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BookingDto {

    public static class CreateBookingRequest {
        private UUID complexId;
        private UUID spaceId;
        private UUID clientId;
        private String clientName;
        private String clientPhone;
        private String clientEmail;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private LocalDate bookingDate;
        private Integer durationHours;
        private Double amount;
        private Boolean isAppBooking;

        public CreateBookingRequest() {}

        public UUID getComplexId() { return complexId; }
        public void setComplexId(UUID complexId) { this.complexId = complexId; }

        public UUID getSpaceId() { return spaceId; }
        public void setSpaceId(UUID spaceId) { this.spaceId = spaceId; }

        public UUID getClientId() { return clientId; }
        public void setClientId(UUID clientId) { this.clientId = clientId; }

        public String getClientName() { return clientName; }
        public void setClientName(String clientName) { this.clientName = clientName; }

        public String getClientPhone() { return clientPhone; }
        public void setClientPhone(String clientPhone) { this.clientPhone = clientPhone; }

        public String getClientEmail() { return clientEmail; }
        public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }

        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

        public LocalDate getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

        public Integer getDurationHours() { return durationHours; }
        public void setDurationHours(Integer durationHours) { this.durationHours = durationHours; }

        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }

        public Boolean getIsAppBooking() { return isAppBooking; }
        public void setIsAppBooking(Boolean isAppBooking) { this.isAppBooking = isAppBooking; }
    }

    public static class UpdateStatusRequest {
        private String status;
        private String reason;

        public UpdateStatusRequest() {}

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class AvailableSlotDto {
        private String timeFrom;
        private String timeTo;
        private List<UUID> availableSpaceIds;

        public AvailableSlotDto() {}

        public AvailableSlotDto(String timeFrom, String timeTo, List<UUID> availableSpaceIds) {
            this.timeFrom = timeFrom;
            this.timeTo = timeTo;
            this.availableSpaceIds = availableSpaceIds;
        }

        public String getTimeFrom() { return timeFrom; }
        public void setTimeFrom(String timeFrom) { this.timeFrom = timeFrom; }

        public String getTimeTo() { return timeTo; }
        public void setTimeTo(String timeTo) { this.timeTo = timeTo; }

        public List<UUID> getAvailableSpaceIds() { return availableSpaceIds; }
        public void setAvailableSpaceIds(List<UUID> availableSpaceIds) { this.availableSpaceIds = availableSpaceIds; }
    }
}

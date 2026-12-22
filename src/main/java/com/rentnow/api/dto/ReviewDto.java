package com.rentnow.api.dto;

import java.util.UUID;

public class ReviewDto {

    public static class CreateReviewRequest {
        private UUID complexId;
        private UUID bookingId;
        private UUID clientId;
        private String clientName;
        private Integer score;
        private String comment;

        public CreateReviewRequest() {}

        public UUID getComplexId() { return complexId; }
        public void setComplexId(UUID complexId) { this.complexId = complexId; }

        public UUID getBookingId() { return bookingId; }
        public void setBookingId(UUID bookingId) { this.bookingId = bookingId; }

        public UUID getClientId() { return clientId; }
        public void setClientId(UUID clientId) { this.clientId = clientId; }

        public String getClientName() { return clientName; }
        public void setClientName(String clientName) { this.clientName = clientName; }

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}

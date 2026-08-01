package com.airtravel.booking_service.mapper;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.entity.Booking;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Enhanced Mapper for Booking entity and DTOs - Epic 4 Compatible
 */
@Component
public class BookingMapper {

    /**
     * Convert BookingRequest to Booking entity
     */
    public Booking toEntity(BookingRequest request, Long userId, BigDecimal totalAmount) {
        if (request == null) {
            return null;
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setFlightId(request.getFlightId());
        booking.setPassengerName(request.getPassengerName());
        booking.setPassengerEmail(request.getPassengerEmail());
        booking.setPassengerPhone(request.getPassengerPhone());
        booking.setSeatsBooked(request.getSeatsRequested());
        booking.setTotalAmount(totalAmount);
        booking.setBookingReference(generateBookingReference());

        return booking;
    }

    /**
     * Convert Booking entity to BookingResponse DTO
     */
    public BookingResponse toResponse(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getBookingId());
        response.setBookingReference(booking.getBookingReference());
        response.setUserId(booking.getUserId());
        response.setFlightId(booking.getFlightId());
        response.setPassengerName(booking.getPassengerName());
        response.setPassengerEmail(booking.getPassengerEmail());
        response.setPassengerPhone(booking.getPassengerPhone());
        response.setSeatsBooked(booking.getSeatsBooked());
        response.setTotalAmount(booking.getTotalAmount());
        response.setBookingStatus(booking.getBookingStatus().name());
        response.setPaymentStatus(booking.getPaymentStatus().name());
        response.setBookingDate(booking.getBookingDate());
        response.setCancelledAt(booking.getCancelledAt());

        return response;
    }

    /**
     * Convert Booking entity to BookingHistoryResponse DTO
     */
    public BookingHistoryResponse toHistoryResponse(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingHistoryResponse response = new BookingHistoryResponse();
        response.setBookingReference(booking.getBookingReference());
        response.setFlightId(booking.getFlightId());
        response.setPassengerName(booking.getPassengerName());
        response.setSeatsBooked(booking.getSeatsBooked());
        response.setTotalAmount(booking.getTotalAmount());
        response.setBookingStatus(booking.getBookingStatus().name());
        response.setBookingDate(booking.getBookingDate());
        response.setCancelledAt(booking.getCancelledAt());

        return response;
    }

    /**
     * Convert list of Booking entities to list of BookingResponse DTOs
     */
    public List<BookingResponse> toResponseList(List<Booking> bookings) {
        if (bookings == null) {
            return null;
        }

        return bookings.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of Booking entities to list of BookingHistoryResponse DTOs
     */
    public List<BookingHistoryResponse> toHistoryResponseList(List<Booking> bookings) {
        if (bookings == null) {
            return null;
        }

        return bookings.stream()
                .map(this::toHistoryResponse)
                .collect(Collectors.toList());
    }

    // Static methods for Epic 4 compatibility
    public static BookingResponse toBookingResponse(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getBookingId());
        response.setBookingReference(booking.getBookingReference());
        response.setUserId(booking.getUserId());
        response.setFlightId(booking.getFlightId());
        response.setPassengerName(booking.getPassengerName());
        response.setPassengerEmail(booking.getPassengerEmail());
        response.setPassengerPhone(booking.getPassengerPhone());
        response.setSeatsBooked(booking.getSeatsBooked());
        response.setTotalAmount(booking.getTotalAmount());
        response.setBookingStatus(booking.getBookingStatus().name());
        response.setPaymentStatus(booking.getPaymentStatus().name());
        response.setBookingDate(booking.getBookingDate());
        response.setCancelledAt(booking.getCancelledAt());

        return response;
    }

    public static List<BookingHistoryResponse> toBookingHistoryResponseList(List<Booking> bookings) {
        if (bookings == null) {
            return null;
        }

        return bookings.stream()
                .map(BookingMapper::toBookingHistoryResponse)
                .collect(Collectors.toList());
    }

    public static BookingHistoryResponse toBookingHistoryResponse(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingHistoryResponse response = new BookingHistoryResponse();
        response.setBookingReference(booking.getBookingReference());
        response.setFlightId(booking.getFlightId());
        response.setPassengerName(booking.getPassengerName());
        response.setSeatsBooked(booking.getSeatsBooked());
        response.setTotalAmount(booking.getTotalAmount());
        response.setBookingStatus(booking.getBookingStatus().name());
        response.setBookingDate(booking.getBookingDate());
        response.setCancelledAt(booking.getCancelledAt());

        return response;
    }

    /**
     * Generate booking reference
     */
    private String generateBookingReference() {
        return "BK" + System.currentTimeMillis();
    }

    // Response DTOs
    public static class BookingResponse {
        private Long bookingId;
        private String bookingReference;
        private Long userId;
        private Long flightId;
        private String passengerName;
        private String passengerEmail;
        private String passengerPhone;
        private Integer seatsBooked;
        private BigDecimal totalAmount;
        private String bookingStatus;
        private String paymentStatus;
        private LocalDateTime bookingDate;
        private LocalDateTime cancelledAt;

        // Getters and setters
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

        public String getBookingReference() { return bookingReference; }
        public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getFlightId() { return flightId; }
        public void setFlightId(Long flightId) { this.flightId = flightId; }

        public String getPassengerName() { return passengerName; }
        public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

        public String getPassengerEmail() { return passengerEmail; }
        public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }

        public String getPassengerPhone() { return passengerPhone; }
        public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }

        public Integer getSeatsBooked() { return seatsBooked; }
        public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public String getBookingStatus() { return bookingStatus; }
        public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

        public LocalDateTime getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

        public LocalDateTime getCancelledAt() { return cancelledAt; }
        public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    }

    public static class BookingHistoryResponse {
        private String bookingReference;
        private Long flightId;
        private String passengerName;
        private Integer seatsBooked;
        private BigDecimal totalAmount;
        private String bookingStatus;
        private LocalDateTime bookingDate;
        private LocalDateTime cancelledAt;

        // Getters and setters
        public String getBookingReference() { return bookingReference; }
        public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

        public Long getFlightId() { return flightId; }
        public void setFlightId(Long flightId) { this.flightId = flightId; }

        public String getPassengerName() { return passengerName; }
        public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

        public Integer getSeatsBooked() { return seatsBooked; }
        public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public String getBookingStatus() { return bookingStatus; }
        public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

        public LocalDateTime getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

        public LocalDateTime getCancelledAt() { return cancelledAt; }
        public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    }
}

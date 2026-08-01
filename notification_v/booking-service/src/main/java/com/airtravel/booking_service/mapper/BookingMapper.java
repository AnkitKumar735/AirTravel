package com.airtravel.booking_service.mapper;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.entity.BookingPassenger; // multi-passenger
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
        // Added fields
        if (booking.getTravelClass() != null) response.setTravelClass(booking.getTravelClass().name());
        response.setUnitPrice(booking.getUnitPrice());
        response.setFlightNumber(booking.getFlightNumber());
        response.setOriginCity(booking.getOriginCity());
        response.setDestinationCity(booking.getDestinationCity());
        response.setDepartureTime(booking.getDepartureTime());
        response.setArrivalTime(booking.getArrivalTime());
        response.setDelayMinutes(booking.getDelayMinutes());
        // NEW passenger mapping
        if (booking.getPassengers() != null && !booking.getPassengers().isEmpty()) {
            response.setPassengerCount(booking.getPassengers().size());
            response.setPassengers(booking.getPassengers().stream()
                .map(bp -> new PassengerInfo(bp.getName(), bp.getEmail(), bp.getPhone(), bp.getSeatIndex()))
                .collect(java.util.stream.Collectors.toList()));
        } else {
            response.setPassengerCount(booking.getSeatsBooked());
        }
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
        // NEW passenger count only
        if (booking.getPassengers() != null && !booking.getPassengers().isEmpty()) {
            response.setPassengerCount(booking.getPassengers().size());
        } else {
            response.setPassengerCount(booking.getSeatsBooked());
        }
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
        // Added fields
        if (booking.getTravelClass() != null) response.setTravelClass(booking.getTravelClass().name());
        response.setUnitPrice(booking.getUnitPrice());
        response.setFlightNumber(booking.getFlightNumber());
        response.setOriginCity(booking.getOriginCity());
        response.setDestinationCity(booking.getDestinationCity());
        response.setDepartureTime(booking.getDepartureTime());
        response.setArrivalTime(booking.getArrivalTime());
        response.setDelayMinutes(booking.getDelayMinutes());
        // NEW passengers
        if (booking.getPassengers() != null && !booking.getPassengers().isEmpty()) {
            response.setPassengerCount(booking.getPassengers().size());
            response.setPassengers(booking.getPassengers().stream()
                .map(bp -> new PassengerInfo(bp.getName(), bp.getEmail(), bp.getPhone(), bp.getSeatIndex()))
                .collect(java.util.stream.Collectors.toList()));
        } else {
            response.setPassengerCount(booking.getSeatsBooked());
        }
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
        if (booking.getPassengers() != null && !booking.getPassengers().isEmpty()) {
            response.setPassengerCount(booking.getPassengers().size());
        } else {
            response.setPassengerCount(booking.getSeatsBooked());
        }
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
        // New fields
        private String travelClass;
        private BigDecimal unitPrice;
        private String flightNumber;
        private String originCity;
        private String destinationCity;
        private LocalDateTime departureTime;
        private LocalDateTime arrivalTime;
        private Integer delayMinutes;
        // NEW
        private Integer passengerCount;
        private java.util.List<PassengerInfo> passengers;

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

        public String getTravelClass() { return travelClass; }
        public void setTravelClass(String travelClass) { this.travelClass = travelClass; }

        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

        public String getFlightNumber() { return flightNumber; }
        public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

        public String getOriginCity() { return originCity; }
        public void setOriginCity(String originCity) { this.originCity = originCity; }

        public String getDestinationCity() { return destinationCity; }
        public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }

        public LocalDateTime getDepartureTime() { return departureTime; }
        public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

        public LocalDateTime getArrivalTime() { return arrivalTime; }
        public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }

        public Integer getDelayMinutes() { return delayMinutes; }
        public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }
        public Integer getPassengerCount() { return passengerCount; }
        public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
        public java.util.List<PassengerInfo> getPassengers() { return passengers; }
        public void setPassengers(java.util.List<PassengerInfo> passengers) { this.passengers = passengers; }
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
        // NEW
        private Integer passengerCount;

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
        public Integer getPassengerCount() { return passengerCount; }
        public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
    }

    // NEW DTO
    public static class PassengerInfo {
        private String name; private String email; private String phone; private Integer seatIndex;
        public PassengerInfo() {}
        public PassengerInfo(String name, String email, String phone, Integer seatIndex) { this.name = name; this.email = email; this.phone = phone; this.seatIndex = seatIndex; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Integer getSeatIndex() { return seatIndex; }
        public void setSeatIndex(Integer seatIndex) { this.seatIndex = seatIndex; }
    }
}

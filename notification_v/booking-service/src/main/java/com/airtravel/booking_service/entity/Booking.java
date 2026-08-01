package com.airtravel.booking_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.math.RoundingMode;

/**
 * Enhanced Booking entity for Epic 4 - Passenger Flight Operations
 * Supports multi-class booking and payment processing
 */
@Entity
@Table(name = "bookings", indexes = {
    @Index(name = "idx_user_bookings", columnList = "user_id, booking_date"),
    @Index(name = "idx_booking_reference", columnList = "booking_reference"),
    @Index(name = "idx_flight_bookings", columnList = "flight_id, travel_class")
})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long bookingId;

    @NotBlank(message = "Booking reference is required")
    @Column(name = "booking_reference", unique = true, nullable = false, length = 10)
    private String bookingReference;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull(message = "Flight ID is required")
    @Column(name = "flight_id", nullable = false)
    private Long flightId;

    @NotBlank(message = "Passenger name is required")
    @Column(name = "passenger_name", nullable = false)
    private String passengerName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Passenger email is required")
    @Column(name = "passenger_email", nullable = false)
    private String passengerEmail;

    @Column(name = "passenger_phone")
    private String passengerPhone;

    @NotNull(message = "Seats booked is required")
    @Positive(message = "Seats booked must be positive")
    @Column(name = "seats_booked")
    private Integer seatsBooked = 1;

    @NotNull(message = "Travel class is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "travel_class", nullable = false)
    private TravelClass travelClass = TravelClass.ECONOMY;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Unit price must be positive")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Total amount must be positive")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    // Flat convenience fee (applied per booking irrespective of seats)
    @Transient
    private final BigDecimal convenienceFee = new BigDecimal("350.00");

    // Transient GST amount (derived) for response convenience
    @Transient
    private BigDecimal gstAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status")
    private BookingStatus bookingStatus = BookingStatus.CONFIRMED;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "booking_date")
    private LocalDateTime bookingDate = LocalDateTime.now();

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // Payment details
    @Column(name = "payment_method")
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Column(name = "payment_reference")
    private String paymentReference;

    @Column(name = "payment_completed_at")
    private LocalDateTime paymentCompletedAt;

    // Flight details snapshot for easy access
    @Column(name = "flight_number")
    private String flightNumber;

    @Column(name = "origin_city")
    private String originCity;

    @Column(name = "destination_city")
    private String destinationCity;

    @Column(name = "departure_time")
    private LocalDateTime departureTime;

    @Column(name = "arrival_time")
    private LocalDateTime arrivalTime;

    @Column(name = "original_departure_time")
    private LocalDateTime originalDepartureTime; // snapshot of first scheduled departure

    @Column(name = "delay_minutes")
    private Integer delayMinutes; // delay relative to original

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BookingPassenger> passengers = new ArrayList<>();

    public enum TravelClass {
        ECONOMY("Economy"),
        BUSINESS("Business"),
        FIRST_CLASS("First Class");

        private final String displayName;

        TravelClass(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    public enum BookingStatus {
        CONFIRMED, CANCELLED, PENDING_PAYMENT
    }

    public enum PaymentStatus {
        PENDING, COMPLETED, FAILED, REFUNDED, REFUND_PENDING
    }

    public enum PaymentMethod {
        CREDIT_CARD("Credit Card"),
        DEBIT_CARD("Debit Card"),
        UPI("UPI"),
        NET_BANKING("Net Banking"),
        DIGITAL_WALLET("Digital Wallet");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }
    }

    // Constructors
    public Booking() {}

    public Booking(Long userId, Long flightId, String passengerName, String passengerEmail,
                   Integer seatsBooked, TravelClass travelClass, BigDecimal unitPrice) {
        this.userId = userId;
        this.flightId = flightId;
        this.passengerName = passengerName;
        this.passengerEmail = passengerEmail;
        this.seatsBooked = seatsBooked;
        this.travelClass = travelClass;
        this.unitPrice = unitPrice;
        // total & gst computed with convenience fee
        recomputeTotals();
        this.bookingStatus = BookingStatus.PENDING_PAYMENT;
        this.paymentStatus = PaymentStatus.PENDING;
        generateBookingReference();
    }

    // Business methods
    private void generateBookingReference() {
        // Generate a 10-character booking reference
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        this.bookingReference = sb.toString();
    }

    public void confirmPayment(PaymentMethod method, String paymentRef) {
        this.paymentMethod = method;
        this.paymentReference = paymentRef;
        this.paymentStatus = PaymentStatus.COMPLETED;
        this.bookingStatus = BookingStatus.CONFIRMED;
        this.paymentCompletedAt = LocalDateTime.now();
    }

    public void failPayment() {
        this.paymentStatus = PaymentStatus.FAILED;
        this.bookingStatus = BookingStatus.PENDING_PAYMENT;
    }

    public void cancelBooking() {
        if (this.bookingStatus == BookingStatus.CONFIRMED) {
            this.bookingStatus = BookingStatus.CANCELLED;
            if (this.paymentStatus == PaymentStatus.COMPLETED) {
                this.paymentStatus = PaymentStatus.REFUND_PENDING;
            }
            this.cancelledAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot cancel booking in current status: " + this.bookingStatus);
        }
    }

    public void processRefund() {
        if (this.paymentStatus == PaymentStatus.REFUND_PENDING) {
            this.paymentStatus = PaymentStatus.REFUNDED;
        }
    }

    public boolean isActive() {
        return this.bookingStatus == BookingStatus.CONFIRMED;
    }

    public boolean canBeCancelled() {
        return this.bookingStatus == BookingStatus.CONFIRMED &&
               this.departureTime != null &&
               this.departureTime.isAfter(LocalDateTime.now().plusHours(24)); // 24-hour cancellation policy
    }

    public void updateFlightDetails(String flightNumber, String originCity, String destinationCity,
                                   LocalDateTime departureTime, LocalDateTime arrivalTime) {
        this.flightNumber = flightNumber;
        this.originCity = originCity;
        this.destinationCity = destinationCity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public void updateFlightDetails(String flightNumber, String originCity, String destinationCity,
                                   LocalDateTime departureTime, LocalDateTime arrivalTime,
                                   LocalDateTime originalDepartureTime, Integer delayMinutes) {
        updateFlightDetails(flightNumber, originCity, destinationCity, departureTime, arrivalTime);
        this.originalDepartureTime = originalDepartureTime;
        this.delayMinutes = delayMinutes;
    }

    public List<BookingPassenger> getPassengers() { return passengers; }
    public void setPassengers(List<BookingPassenger> passengers) { this.passengers = passengers; }
    public void addPassenger(BookingPassenger p) {
        if (p != null) {
            p.setBooking(this);
            this.passengers.add(p);
        }
    }
    public void clearPassengers() {
        if (this.passengers != null) this.passengers.clear();
    }

    // Getters and Setters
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
    public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; recomputeTotals(); }

    public TravelClass getTravelClass() { return travelClass; }
    public void setTravelClass(TravelClass travelClass) { this.travelClass = travelClass; recomputeTotals(); }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; recomputeTotals(); }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) {
        if (totalAmount == null) return;
        this.totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);
        // Derive gstAmount if unitPrice & seats known
        if (unitPrice != null && seatsBooked != null && seatsBooked > 0) {
            try {
                BigDecimal baseTotal = unitPrice.multiply(BigDecimal.valueOf(seatsBooked));
                BigDecimal derivedGst = this.totalAmount.subtract(baseTotal).subtract(convenienceFee);
                if (derivedGst.signum() < 0) derivedGst = BigDecimal.ZERO;
                this.gstAmount = derivedGst.setScale(2, RoundingMode.HALF_UP);
            } catch (Exception ignored) {}
        }
    }
    public BigDecimal getConvenienceFee() { return convenienceFee; }
    public BigDecimal getGstAmount() { return gstAmount; }

    public BookingStatus getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(BookingStatus bookingStatus) { this.bookingStatus = bookingStatus; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }

    public LocalDateTime getPaymentCompletedAt() { return paymentCompletedAt; }
    public void setPaymentCompletedAt(LocalDateTime paymentCompletedAt) { this.paymentCompletedAt = paymentCompletedAt; }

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

    public LocalDateTime getOriginalDepartureTime() { return originalDepartureTime; }
    public void setOriginalDepartureTime(LocalDateTime originalDepartureTime) { this.originalDepartureTime = originalDepartureTime; }
    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }

    private void recomputeTotals() {
        if (unitPrice == null || seatsBooked == null || seatsBooked <= 0) return;
        BigDecimal baseTotal = unitPrice.multiply(BigDecimal.valueOf(seatsBooked));
        BigDecimal rate = getGstRateForClass(this.travelClass);
        this.gstAmount = baseTotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        this.totalAmount = baseTotal.add(gstAmount).add(convenienceFee).setScale(2, RoundingMode.HALF_UP);
    }

    @PostLoad
    private void initDerivedFields() {
        try {
            if (unitPrice != null && seatsBooked != null && totalAmount != null) {
                BigDecimal baseTotal = unitPrice.multiply(BigDecimal.valueOf(seatsBooked));
                BigDecimal derivedGst = totalAmount.subtract(baseTotal).subtract(convenienceFee);
                if (derivedGst.signum() < 0) derivedGst = BigDecimal.ZERO;
                this.gstAmount = derivedGst.setScale(2, RoundingMode.HALF_UP);
            }
        } catch (Exception ignored) {}
    }

    private BigDecimal getGstRateForClass(TravelClass tc) {
        if (tc == null) return new BigDecimal("0.05");
        return switch (tc) {
            case BUSINESS, FIRST_CLASS -> new BigDecimal("0.18");
            case ECONOMY -> new BigDecimal("0.05");
        };
    }
}

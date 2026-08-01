package com.airtravel.booking_service.repository;

import com.airtravel.booking_service.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Enhanced Booking repository for Epic 4 - Passenger Flight Operations
 * Supports booking history, statistics, and comprehensive booking management
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    // Epic 4 - Feature 4.3: Booking History with pagination
    Page<Booking> findByUserId(Long userId, Pageable pageable);
    Page<Booking> findByUserIdAndBookingStatus(Long userId, Booking.BookingStatus status, Pageable pageable);

    // Legacy methods for backward compatibility
    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);

    @Query("SELECT b FROM Booking b WHERE b.userId = :userId AND b.bookingStatus = 'CONFIRMED' ORDER BY b.bookingDate DESC")
    List<Booking> findActiveBookingsByUserId(@Param("userId") Long userId);

    List<Booking> findByFlightId(Long flightId);
    List<Booking> findByBookingStatus(Booking.BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.flightId = :flightId AND b.bookingStatus = 'CONFIRMED'")
    long countActiveBookingsForFlight(@Param("flightId") Long flightId);

    @Query("SELECT b FROM Booking b WHERE b.bookingDate BETWEEN :startDate AND :endDate ORDER BY b.bookingDate DESC")
    List<Booking> findByBookingDateRange(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    // Epic 4 - User statistics and analytics
    long countByUserId(Long userId);
    long countByUserIdAndBookingStatus(Long userId, Booking.BookingStatus status);

    @Query("SELECT SUM(b.totalAmount) FROM Booking b WHERE b.userId = :userId AND b.bookingStatus = 'CONFIRMED'")
    BigDecimal getTotalAmountSpentByUser(@Param("userId") Long userId);

    @Query("SELECT MIN(b.bookingDate) FROM Booking b WHERE b.userId = :userId")
    LocalDateTime getFirstBookingDate(@Param("userId") Long userId);

    // Flight and class specific queries
    @Query("SELECT b FROM Booking b WHERE b.flightId = :flightId AND b.travelClass = :travelClass AND b.bookingStatus = 'CONFIRMED'")
    List<Booking> findConfirmedBookingsByFlightAndClass(@Param("flightId") Long flightId,
                                                        @Param("travelClass") Booking.TravelClass travelClass);

    @Query("SELECT SUM(b.seatsBooked) FROM Booking b WHERE b.flightId = :flightId AND b.travelClass = :travelClass AND b.bookingStatus = 'CONFIRMED'")
    Long getTotalSeatsBookedByFlightAndClass(@Param("flightId") Long flightId,
                                           @Param("travelClass") Booking.TravelClass travelClass);

    // Payment status queries
    List<Booking> findByPaymentStatus(Booking.PaymentStatus paymentStatus);

    @Query("SELECT b FROM Booking b WHERE b.paymentStatus = 'PENDING' AND b.bookingDate < :cutoffTime")
    List<Booking> findExpiredPendingPayments(@Param("cutoffTime") LocalDateTime cutoffTime);

    // Recent bookings for dashboard
    @Query("SELECT b FROM Booking b WHERE b.userId = :userId ORDER BY b.bookingDate DESC")
    List<Booking> findRecentBookingsByUser(@Param("userId") Long userId, Pageable pageable);

    // Popular destinations by user bookings
    @Query("SELECT b.destinationCity, COUNT(b) as bookingCount FROM Booking b " +
           "WHERE b.bookingStatus = 'CONFIRMED' " +
           "GROUP BY b.destinationCity ORDER BY bookingCount DESC")
    List<Object[]> findPopularDestinationsByBookings();

    // Travel class preference analysis
    @Query("SELECT b.travelClass, COUNT(b) as classCount FROM Booking b " +
           "WHERE b.userId = :userId AND b.bookingStatus = 'CONFIRMED' " +
           "GROUP BY b.travelClass ORDER BY classCount DESC")
    List<Object[]> getUserTravelClassPreferences(@Param("userId") Long userId);
}

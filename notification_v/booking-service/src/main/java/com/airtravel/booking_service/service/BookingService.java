package com.airtravel.booking_service.service;

import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.repository.BookingRepository;
import com.airtravel.booking_service.mapper.BookingMapper;
import com.airtravel.booking_service.dto.BookingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import com.airtravel.booking_service.notification.NotificationPublisher;
import com.airtravel.booking_service.notification.NotificationEvent;
import java.util.Comparator;
import java.util.stream.Collectors;
import com.airtravel.booking_service.entity.BookingPassenger; // Added for multi-passenger support

/**
 * Enhanced Booking Service for Epic 4 - Passenger Flight Operations
 * Maintains backward compatibility with existing booking functionality
 */
@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NotificationPublisher notificationPublisher;

    private static final String FLIGHT_SERVICE_URL = "http://localhost:8082/api/flights"; // Direct service URL
    private static final String GATEWAY_FLIGHT_SERVICE_URL = "http://localhost:8080/api/flights"; // Gateway fallback

    // Epic 4 Methods - New functionality

    /**
     * Create a new booking (Story 4.2.1) - Epic 4
     */
    @Transactional
    public Booking createBooking(Long userId, BookingRequest request) {
        try {
            String debugTokenPresent = getCurrentJwtToken() != null ? "YES" : "NO";
            System.out.println("[BookingService] createBooking user=" + userId + " flightId=" + request.getFlightId() +
                " seats=" + request.getSeatsBooked() + " class=" + request.getTravelClass() + " JWTTokenPresent=" + debugTokenPresent);
            Map<String, Object> flightDetails = getFlightDetails(request.getFlightId());
            if (flightDetails == null) {
                throw new RuntimeException("Flight not found or not available (details endpoint returned null)");
            }
            Booking.TravelClass travelClass;
            try { travelClass = Booking.TravelClass.valueOf(request.getTravelClass().toUpperCase()); }
            catch (IllegalArgumentException e) { travelClass = Booking.TravelClass.ECONOMY; }
            BigDecimal unitPrice = getPriceForClass(flightDetails, travelClass);
            if (unitPrice == null) {
                throw new RuntimeException("Unable to determine price for selected class");
            }
            // Inline availability using classAvailability map (authoritative snapshot)
            boolean snapshotAvailable = true;
            try {
                Map<String,Object> classAvailability = (Map<String,Object>) flightDetails.get("classAvailability");
                if (classAvailability != null) {
                    String key = switch (travelClass) { case ECONOMY -> "economy"; case BUSINESS -> "business"; case FIRST_CLASS -> "firstClass"; };
                    Map<String,Object> classInfo = (Map<String,Object>) classAvailability.get(key);
                    if (classInfo != null && classInfo.get("available") instanceof Number av) {
                        int available = ((Number) av).intValue();
                        if (available < request.getSeatsBooked()) {
                            snapshotAvailable = false;
                        }
                    }
                }
            } catch (Exception ignored) {}
            if (!snapshotAvailable) {
                throw new RuntimeException("Not enough seats available in " + travelClass.getDisplayName());
            }
            // Optional secondary live check (non-fatal):
            if (!checkSeatAvailability(request.getFlightId(), travelClass, request.getSeatsBooked())) {
                System.err.println("[SeatAvailability] Live check indicated insufficient seats, proceeding because snapshot was sufficient (possible race).");
            }
            Booking booking = new Booking(
                userId,
                request.getFlightId(),
                request.getPassengerName(),
                request.getPassengerEmail(),
                request.getSeatsBooked(),
                travelClass,
                unitPrice
            );
            booking.setPassengerPhone(request.getPassengerPhone());
            updateBookingWithFlightDetails(booking, flightDetails);
            // NEW: Multi-passenger handling (persist BookingPassenger rows)
            try {
                var paxList = request.getPassengers();
                if (paxList != null && !paxList.isEmpty()) {
                    // If seatsBooked mismatches list size, trust list size
                    if (paxList.size() != booking.getSeatsBooked()) {
                        booking.setSeatsBooked(paxList.size());
                    }
                    int idx = 0;
                    for (var pi : paxList) {
                        if (pi != null && pi.getName() != null && !pi.getName().isBlank()) {
                            BookingPassenger bp = new BookingPassenger(pi.getName(), pi.getEmail(), pi.getPhone(), idx++);
                            booking.addPassenger(bp);
                        }
                    }
                }
            } catch (Exception ex) {
                System.err.println("[BookingService] Failed to attach passenger list: " + ex.getMessage());
            }
            return bookingRepository.save(booking);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create booking: " + e.getMessage(), e);
        }
    }

    /** Build booking object without persisting (used for provisional flow) */
    public Booking buildBooking(Long userId, BookingRequest request) {
        Map<String, Object> flightDetails = getFlightDetails(request.getFlightId());
        if (flightDetails == null) {
            throw new RuntimeException("Flight not found or not available");
        }
        Booking.TravelClass travelClass;
        try { travelClass = Booking.TravelClass.valueOf(request.getTravelClass().toUpperCase()); }
        catch (IllegalArgumentException e) { travelClass = Booking.TravelClass.ECONOMY; }
        BigDecimal unitPrice = getPriceForClass(flightDetails, travelClass);
        if (unitPrice == null) {
            throw new RuntimeException("Unable to determine price for selected class");
        }
        boolean snapshotAvailable = true;
        try {
            Map<String,Object> classAvailability = (Map<String,Object>) flightDetails.get("classAvailability");
            if (classAvailability != null) {
                String key = switch (travelClass) { case ECONOMY -> "economy"; case BUSINESS -> "business"; case FIRST_CLASS -> "firstClass"; };
                Map<String,Object> classInfo = (Map<String,Object>) classAvailability.get(key);
                if (classInfo != null && classInfo.get("available") instanceof Number av) {
                    int available = ((Number) av).intValue();
                    if (available < request.getSeatsBooked()) { snapshotAvailable = false; }
                }
            }
        } catch (Exception ignored) {}
        if (!snapshotAvailable) {
            throw new RuntimeException("Not enough seats available in " + travelClass.getDisplayName());
        }
        Booking booking = new Booking(
            userId,
            request.getFlightId(),
            request.getPassengerName(),
            request.getPassengerEmail(),
            request.getSeatsBooked(),
            travelClass,
            unitPrice
        );
        booking.setPassengerPhone(request.getPassengerPhone());
        updateBookingWithFlightDetails(booking, flightDetails);
        // NEW: attach passengers (provisional booking)
        try {
            var paxList = request.getPassengers();
            if (paxList != null && !paxList.isEmpty()) {
                if (paxList.size() != booking.getSeatsBooked()) {
                    booking.setSeatsBooked(paxList.size());
                }
                int idx = 0;
                for (var pi : paxList) {
                    if (pi != null && pi.getName() != null && !pi.getName().isBlank()) {
                        BookingPassenger bp = new BookingPassenger(pi.getName(), pi.getEmail(), pi.getPhone(), idx++);
                        booking.addPassenger(bp);
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("[BookingService] Failed to attach passenger list (provisional): " + ex.getMessage());
        }
        return booking; // NOT saved
    }

    /**
     * Confirm flight booking and update seat availability - Epic 4
     */
    @Transactional
    public void confirmFlightBooking(Booking booking) {
        try {
            // Call flight service to update seat availability
            String url = flightBaseUrl() + "/" + booking.getFlightId() + "/book-seats";

            Map<String, Object> requestBody = Map.of(
                "travelClass", booking.getTravelClass().name(),
                "seatsToBook", booking.getSeatsBooked()
            );

            HttpHeaders headers = createAuthHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody()==null) {
                // Fallback via gateway if direct failed or body null
                try {
                    String gwUrl = GATEWAY_FLIGHT_SERVICE_URL + "/" + booking.getFlightId() + "/book-seats";
                    System.err.println("[BookingService] Direct seat booking failed (status=" + response.getStatusCode() + ") retry via gateway: " + gwUrl);
                    response = restTemplate.postForEntity(gwUrl, entity, Map.class);
                } catch (Exception gx) {
                    throw new RuntimeException("Seat booking failed (direct & gateway): " + gx.getMessage(), gx);
                }
            }

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && !(Boolean) responseBody.get("success")) {
                    throw new RuntimeException("Failed to confirm seats with flight service");
                }
            } else {
                throw new RuntimeException("Flight service returned error: " + response.getStatusCode());
            }

            // Publish booking confirmed notification (if already confirmed via payment)
            publishBookingConfirmed(booking);

        } catch (Exception e) {
            throw new RuntimeException("Failed to confirm flight booking: " + e.getMessage(), e);
        }
    }

    /**
     * Cancel booking and release seats (Story 4.2.2) - Epic 4
     */
    @Transactional
    public void cancelBooking(Booking booking) {
        try {
            // Cancel the booking
            booking.cancelBooking();
            bookingRepository.save(booking);
            // Publish cancellation notification
            publishBookingCancelled(booking);
            // Release seats back to flight
            releaseSeatToFlight(booking);

        } catch (Exception e) {
            throw new RuntimeException("Failed to cancel booking: " + e.getMessage(), e);
        }
    }

    // Legacy Methods - Backward compatibility

    /**
     * Search flights (Legacy method for existing controller)
     */
    public List<Map<String, Object>> searchFlights(String origin, String destination, String departureDate) {
        try {
            String url = "http://localhost:8082/api/passenger/flights/search";
            String params = String.format("?origin=%s&destination=%s&departureDate=%s",
                origin, destination, departureDate != null ? departureDate : "");

            ResponseEntity<Map> response = restTemplate.getForEntity(url + params, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                if ((Boolean) responseBody.get("success")) {
                    return (List<Map<String, Object>>) responseBody.get("flights");
                }
            }
            return new ArrayList<>();

        } catch (Exception e) {
            System.err.println("Error searching flights: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get available destinations (Legacy method)
     */
    public List<String> getAvailableDestinations() {
        try {
            String url = "http://localhost:8082/api/flights/destinations";
            ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            return new ArrayList<>();

        } catch (Exception e) {
            System.err.println("Error getting destinations: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get available origins (Legacy method)
     */
    public List<String> getAvailableOrigins() {
        try {
            String url = "http://localhost:8082/api/flights/origins";
            ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            return new ArrayList<>();

        } catch (Exception e) {
            System.err.println("Error getting origins: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Book flight (Legacy method with old DTO)
     */
    @Transactional
    public BookingMapper.BookingResponse bookFlight(com.airtravel.booking_service.dto.BookingRequest request, Long userId) {
        try {
            // Ensure seatsBooked is set (use seatsRequested if seatsBooked is null)
            if (request.getSeatsBooked() == null && request.getSeatsRequested() != null) {
                request.setSeatsBooked(request.getSeatsRequested());
            }

            // Ensure travelClass is set with default value if null
            if (request.getTravelClass() == null) {
                request.setTravelClass("ECONOMY");
            }

            // Create booking using the request directly
            Booking booking = createBooking(userId, request);

            // For legacy, auto-confirm the booking (skip payment step)
            booking.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "LEGACY_" + System.currentTimeMillis());
            confirmFlightBooking(booking); // confirmFlightBooking will publish the notification
            bookingRepository.save(booking);
            return BookingMapper.toBookingResponse(booking);

        } catch (Exception e) {
            throw new RuntimeException("Failed to book flight: " + e.getMessage(), e);
        }
    }

    /**
     * Get booking by reference (Legacy method)
     */
    public BookingMapper.BookingResponse getBookingByReference(String bookingReference, Long userId) {
        try {
            Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

            if (!booking.getUserId().equals(userId)) {
                throw new RuntimeException("Access denied");
            }

            return BookingMapper.toBookingResponse(booking);

        } catch (Exception e) {
            throw new RuntimeException("Failed to get booking: " + e.getMessage(), e);
        }
    }

    /**
     * Cancel booking by reference (Legacy method)
     */
    @Transactional
    public BookingMapper.BookingResponse cancelBooking(String bookingReference, Long userId) {
        try {
            Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

            if (!booking.getUserId().equals(userId)) {
                throw new RuntimeException("Access denied");
            }

            // Use new cancel method
            cancelBooking(booking);

            return BookingMapper.toBookingResponse(booking);

        } catch (Exception e) {
            throw new RuntimeException("Failed to cancel booking: " + e.getMessage(), e);
        }
    }

    /**
     * Get passenger booking history (Legacy method)
     */
    public List<BookingMapper.BookingHistoryResponse> getPassengerBookingHistory(Long userId) {
        try {
            List<Booking> bookings = bookingRepository.findByUserIdOrderByBookingDateDesc(userId);
            return BookingMapper.toBookingHistoryResponseList(bookings);

        } catch (Exception e) {
            throw new RuntimeException("Failed to get booking history: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieve all bookings for a given flight (Admin use only)
     */
    @Transactional(readOnly = true) // ensure lazy passengers initialized within session
    public List<BookingMapper.BookingResponse> getBookingsByFlightForAdmin(Long flightId) {
        List<Booking> bookings = bookingRepository.findByFlightId(flightId);
        // Force initialize passenger collections safely
        for (Booking b : bookings) {
            try { if (b.getPassengers() != null) b.getPassengers().size(); } catch (Exception ignored) {}
        }
        bookings.sort(Comparator.comparing(Booking::getBookingDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        return bookings.stream().map(BookingMapper::toBookingResponse).collect(Collectors.toList());
    }

    // Helper methods (Epic 4)

    /**
     * Get JWT token from current request context
     */
    private String getCurrentJwtToken() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication instanceof com.airtravel.booking_service.config.JwtAuthenticationFilter.UserAuthenticationToken) {
                var attrs = org.springframework.web.context.request.RequestContextHolder.currentRequestAttributes();
                Object attrToken = attrs.getAttribute("JWT_TOKEN", org.springframework.web.context.request.RequestAttributes.SCOPE_REQUEST);
                if (attrToken instanceof String t && !t.isBlank()) {
                    return t;
                }
                // Fallback: try raw Authorization header if present
                try {
                    var servletReq = (jakarta.servlet.http.HttpServletRequest) ((org.springframework.web.context.request.ServletRequestAttributes) attrs).getRequest();
                    String authHeader = servletReq.getHeader("Authorization");
                    if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        return authHeader.substring(7);
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            System.err.println("Error getting JWT token: " + e.getMessage());
        }
        return null;
    }

    /**
     * Create HTTP headers with JWT token for service-to-service calls
     */
    private HttpHeaders createAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        String token = getCurrentJwtToken();
        if (token != null) {
            headers.set("Authorization", "Bearer " + token);
        }

        // Also add user info from security context as fallback
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth instanceof com.airtravel.booking_service.config.JwtAuthenticationFilter.UserAuthenticationToken userAuth) {
                headers.set("X-User-Email", (String) userAuth.getPrincipal());
                headers.set("X-User-Role", userAuth.getRole());
                headers.set("X-User-Id", String.valueOf(userAuth.getUserId()));
            }
        } catch (Exception e) {
            System.err.println("Error setting user headers: " + e.getMessage());
        }

        return headers;
    }

    private String flightBaseUrl() {
        return FLIGHT_SERVICE_URL; // primary (direct). Could make dynamic later
    }

    public Map<String, Object> getFlightDetails(Long flightId) {
        try {
            String url = flightBaseUrl() + "/" + flightId + "/details";
            HttpHeaders headers = createAuthHeaders();
            String authHeader = headers.getFirst("Authorization");
            System.out.println("[BookingService] Fetching flight details direct URL=" + url + ", AuthHeaderPresent=" + (authHeader != null));
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if ((!response.getStatusCode().is2xxSuccessful() || response.getBody()==null) || Boolean.FALSE.equals(response.getBody().get("success"))) {
                // Fallback attempt through gateway
                try {
                    String gwUrl = GATEWAY_FLIGHT_SERVICE_URL + "/" + flightId + "/details";
                    System.err.println("[BookingService] Direct flight details failed (status=" + response.getStatusCode() + ") retry via gateway: " + gwUrl);
                    response = restTemplate.exchange(gwUrl, HttpMethod.GET, entity, Map.class);
                } catch (Exception gx) {
                    throw new RuntimeException("Flight details fetch failed (direct & gateway): " + gx.getMessage(), gx);
                }
            }
            if (response.getStatusCode().is2xxSuccessful() && response.getBody()!=null && Boolean.TRUE.equals(response.getBody().get("success"))) {
                return (Map<String, Object>) response.getBody().get("flight");
            }
            return null;
        } catch (Exception e) {
            System.err.println("[BookingService] Exception fetching flight details: " + e.getMessage());
            throw new RuntimeException("Failed to get flight details: " + e.getMessage(), e);
        }
    }

    private BigDecimal getPriceForClass(Map<String, Object> flightDetails, Booking.TravelClass travelClass) {
        try {
            Map<String, Object> classAvailability = (Map<String, Object>) flightDetails.get("classAvailability");
            if (classAvailability == null) return null;

            String classKey = switch (travelClass) {
                case ECONOMY -> "economy";
                case BUSINESS -> "business";
                case FIRST_CLASS -> "firstClass";
            };

            Map<String, Object> classInfo = (Map<String, Object>) classAvailability.get(classKey);
            if (classInfo == null) return null;

            Object priceObj = classInfo.get("price");
            if (priceObj instanceof Number) {
                return BigDecimal.valueOf(((Number) priceObj).doubleValue());
            }

            return null;

        } catch (Exception e) {
            return null;
        }
    }

    private boolean checkSeatAvailability(Long flightId, Booking.TravelClass travelClass, int seatsRequested) {
        try {
            // Use availability endpoint with proper authentication
            String url = flightBaseUrl() + "/" + flightId + "/availability?travelClass=" + travelClass.name() + "&seatsNeeded=" + seatsRequested;
            HttpHeaders headers = createAuthHeaders();
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if ((!response.getStatusCode().is2xxSuccessful()) || response.getBody()==null) {
                try {
                    String gwUrl = GATEWAY_FLIGHT_SERVICE_URL + "/" + flightId + "/availability?travelClass=" + travelClass.name() + "&seatsNeeded=" + seatsRequested;
                    System.err.println("[BookingService] Direct availability failed (status=" + response.getStatusCode() + ") retry via gateway");
                    response = restTemplate.exchange(gwUrl, HttpMethod.GET, entity, Map.class);
                } catch (Exception gx) {
                    System.err.println("[SeatAvailability] Both direct & gateway check failed: " + gx.getMessage());
                    return true; // optimistic
                }
            }
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                Object availableObj = body.get("available");
                if (availableObj instanceof Boolean available) {
                    // If not available, include diagnostic info
                    if (!available) {
                        Object availSeats = body.get("availableSeats");
                        System.err.println("[SeatAvailability] Not enough seats: requested=" + seatsRequested +
                                ", available=" + availSeats + ", class=" + travelClass.name());
                    }
                    return available;
                }
            }
            // If response malformed treat as unavailable
            System.err.println("[SeatAvailability] Malformed availability response for flight=" + flightId);
            return false;
        } catch (Exception e) {
            // Log and allow optimistic booking instead of hard fail
            System.err.println("[SeatAvailability] Availability check failed (optimistically allowing): " + e.getMessage());
            return true; // optimistic fallback to avoid false negatives
        }
    }

    private void updateBookingWithFlightDetails(Booking booking, Map<String, Object> flightDetails) {
        try {
            String flightNumber = (String) flightDetails.get("flightNumber");
            String origin = (String) flightDetails.get("origin");
            String destination = (String) flightDetails.get("destination");

            // Parse LocalDateTime from the response
            String departureTimeStr = (String) flightDetails.get("departureTime");
            String arrivalTimeStr = (String) flightDetails.get("arrivalTime");
            String originalDepartureTimeStr = (String) flightDetails.get("originalDepartureTime");
            Object delayObj = flightDetails.get("delayMinutes");

            LocalDateTime departureTime = departureTimeStr != null ? LocalDateTime.parse(departureTimeStr) : null;
            LocalDateTime arrivalTime = arrivalTimeStr != null ? LocalDateTime.parse(arrivalTimeStr) : null;
            LocalDateTime originalDepartureTime = originalDepartureTimeStr != null ? LocalDateTime.parse(originalDepartureTimeStr) : null;
            Integer delayMinutes = null;
            if (delayObj instanceof Number n) delayMinutes = n.intValue();
            else if (delayObj instanceof String s && !s.isBlank()) {
                try { delayMinutes = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
            }

            if (originalDepartureTime != null || delayMinutes != null) {
                booking.updateFlightDetails(flightNumber, origin, destination, departureTime, arrivalTime, originalDepartureTime, delayMinutes);
            } else {
                booking.updateFlightDetails(flightNumber, origin, destination, departureTime, arrivalTime);
            }

        } catch (Exception e) {
            // Log error but don't fail the booking
            System.err.println("Failed to update booking with flight details: " + e.getMessage());
        }
    }

    private void releaseSeatToFlight(Booking booking) {
        try {
            String url = flightBaseUrl() + "/" + booking.getFlightId() + "/release-seats";

            Map<String, Object> requestBody = Map.of(
                "travelClass", booking.getTravelClass().name(),
                "seatsToRelease", booking.getSeatsBooked()
            );

            HttpHeaders headers = createAuthHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            var response = restTemplate.postForEntity(url, entity, Map.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                try {
                    String gwUrl = GATEWAY_FLIGHT_SERVICE_URL + "/" + booking.getFlightId() + "/release-seats";
                    System.err.println("[BookingService] Direct release failed status=" + response.getStatusCode() + " retry via gateway");
                    restTemplate.postForEntity(gwUrl, entity, Map.class);
                } catch (Exception ignore) {}
            }
        } catch (Exception e) {
            // Log error but don't fail the cancellation
            System.err.println("Failed to release seats to flight service: " + e.getMessage());
        }
    }

    // Helper notification methods
    private void publishBookingConfirmed(Booking booking) {
        try {
            if (booking.getBookingStatus() == Booking.BookingStatus.CONFIRMED) {
                NotificationEvent evt = new NotificationEvent(
                        NotificationEvent.EventType.BOOKING_CONFIRMED,
                        booking.getFlightId(),
                        booking.getBookingId(),
                        booking.getUserId(),
                        "Booking Confirmed",
                        "Your booking " + booking.getBookingReference() + " for flight " + booking.getFlightNumber() + " is confirmed.",
                        Map.of("reference", booking.getBookingReference())
                );
                notificationPublisher.bookingConfirmed(evt);
            }
        } catch (Exception ex) {
            System.err.println("[BookingService] Failed to publish booking confirmed notification: " + ex.getMessage());
        }
    }

    private void publishBookingCancelled(Booking booking) {
        try {
            if (booking.getBookingStatus() == Booking.BookingStatus.CANCELLED) {
                NotificationEvent evt = new NotificationEvent(
                        NotificationEvent.EventType.BOOKING_CANCELLED,
                        booking.getFlightId(),
                        booking.getBookingId(),
                        booking.getUserId(),
                        "Booking Cancelled",
                        "Your booking " + booking.getBookingReference() + " for flight " + booking.getFlightNumber() + " was cancelled.",
                        Map.of("reference", booking.getBookingReference())
                );
                notificationPublisher.bookingCancelled(evt);
            }
        } catch (Exception ex) {
            System.err.println("[BookingService] Failed to publish booking cancelled notification: " + ex.getMessage());
        }
    }
}

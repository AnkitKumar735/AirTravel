package com.airtravel.booking_service.service;

import com.airtravel.booking_service.entity.Booking;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class TicketService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final DateTimeFormatter DATE_ONLY = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public byte[] generateTicket(Booking booking) {
        if (booking == null) throw new IllegalArgumentException("Booking cannot be null");
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                float margin = 50f;
                float y = page.getMediaBox().getHeight() - margin;
                float leading = 16f;

                // Header
                y = writeHeading(content, "E-Ticket / Boarding Pass", margin, y, 22);
                y -= leading;
                y = writeSubHeading(content, "Booking Reference: " + sanitize(booking.getBookingReference()), margin, y, 14);
                y -= leading * 0.5f;

                List<String> lines = new ArrayList<>();
                lines.add("Passenger      : " + sanitize(booking.getPassengerName()));
                if (booking.getPassengerEmail() != null)
                    lines.add("Email          : " + sanitize(booking.getPassengerEmail()));
                if (booking.getPassengerPhone() != null)
                    lines.add("Phone          : " + sanitize(booking.getPassengerPhone()));
                lines.add("Flight Number  : " + sanitize(safe(booking.getFlightNumber())));
                // Replace Unicode arrow with ASCII to avoid Type1 font encoding issues
                lines.add("Route          : " + sanitize(safe(booking.getOriginCity())) + " -> " + sanitize(safe(booking.getDestinationCity())));
                if (booking.getDepartureTime() != null)
                    lines.add("Departure      : " + DATE_TIME.format(booking.getDepartureTime()));
                if (booking.getArrivalTime() != null)
                    lines.add("Arrival        : " + DATE_TIME.format(booking.getArrivalTime()));
                if (booking.getOriginalDepartureTime() != null && booking.getDelayMinutes() != null && booking.getDelayMinutes() > 0) {
                    lines.add("Original Dep   : " + DATE_TIME.format(booking.getOriginalDepartureTime()));
                    lines.add("Delay          : " + booking.getDelayMinutes() + " minutes");
                }
                lines.add("Seats Booked   : " + booking.getSeatsBooked());
                if (booking.getTravelClass() != null)
                    lines.add("Class          : " + sanitize(booking.getTravelClass().getDisplayName()));
                if (booking.getUnitPrice() != null)
                    lines.add("Unit Price     : INR " + booking.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
                if (booking.getTotalAmount() != null)
                    lines.add("Total Amount   : INR " + booking.getTotalAmount().setScale(2, RoundingMode.HALF_UP));
                lines.add("Booking Status : " + booking.getBookingStatus());
                lines.add("Payment Status : " + booking.getPaymentStatus());
                if (booking.getPaymentMethod() != null)
                    lines.add("Payment Method : " + sanitize(booking.getPaymentMethod().getDisplayName()));
                if (booking.getPaymentReference() != null)
                    lines.add("Payment Ref    : " + sanitize(booking.getPaymentReference()));
                if (booking.getBookingDate() != null)
                    lines.add("Booked On      : " + DATE_TIME.format(booking.getBookingDate()));
                // NEW: list other passengers if present
                try {
                    if (booking.getPassengers() != null && !booking.getPassengers().isEmpty()) {
                        String others = booking.getPassengers().stream()
                                .map(p -> sanitize(p.getName()))
                                .distinct()
                                .collect(java.util.stream.Collectors.joining("; "));
                        if (!others.isBlank()) {
                            lines.add("Passengers     : " + others);
                        }
                    }
                } catch (Exception ignored) {}

                content.setFont(PDType1Font.HELVETICA, 11);
                for (String rawLine : lines) {
                    String line = sanitize(rawLine);
                    y -= leading;
                    if (y < margin + 60) break; // avoid overflow (simple guard)
                    content.beginText();
                    content.newLineAtOffset(margin, y);
                    content.showText(line);
                    content.endText();
                }

                // Footer / Notes
                y -= leading * 2;
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_OBLIQUE, 9);
                content.newLineAtOffset(margin, y);
                content.showText("Please arrive at the airport 2 hours before departure. Carry valid ID for check-in.");
                content.endText();

                y -= leading;
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_OBLIQUE, 8);
                content.newLineAtOffset(margin, y);
                content.showText("Generated on: " + DATE_TIME.format(java.time.LocalDateTime.now()));
                content.endText();
            }

            doc.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate ticket PDF: " + e.getMessage(), e);
        }
    }

    private String safe(String v) { return v == null ? "-" : v; }

    private String sanitize(String text) {
        if (text == null) return "-";
        // Replace any non-ASCII printable range (outside U+0020 to U+007E) with '?'
        return text.replaceAll("[^\u0020-\u007E]", "?");
    }

    private float writeHeading(PDPageContentStream content, String text, float x, float y, int fontSize) throws IOException {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA_BOLD, fontSize);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
        return y - 4f;
    }

    private float writeSubHeading(PDPageContentStream content, String text, float x, float y, int fontSize) throws IOException {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA, fontSize);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
        return y - 2f;
    }
}

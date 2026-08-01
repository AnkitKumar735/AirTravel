package com.airtravel.booking_service.service;

import com.airtravel.booking_service.entity.Booking;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TicketServiceTest {

    private final TicketService ticketService = new TicketService();

    @AfterEach
    void tearDown() {
        // no-op for now
    }

    @Test
    void generateTicket_nullBooking_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ticketService.generateTicket(null));
        assertEquals("Booking cannot be null", ex.getMessage());
    }

    @Test
    void generateTicket_withTypicalBooking_producesNonEmptyPdf() {
        Booking booking = mock(Booking.class);
        when(booking.getBookingReference()).thenReturn("REF123");
        when(booking.getPassengerName()).thenReturn("John Doe");
        when(booking.getPassengerEmail()).thenReturn("john@example.com");
        when(booking.getPassengerPhone()).thenReturn("+911234567890");
        when(booking.getFlightNumber()).thenReturn("AT123");
        when(booking.getOriginCity()).thenReturn("Mumbai");
        when(booking.getDestinationCity()).thenReturn("Delhi");
        LocalDateTime depart = LocalDateTime.now().plusDays(2);
        LocalDateTime arrive = depart.plusHours(2);
        when(booking.getDepartureTime()).thenReturn(depart);
        when(booking.getArrivalTime()).thenReturn(arrive);
        when(booking.getSeatsBooked()).thenReturn(2);
        when(booking.getUnitPrice()).thenReturn(new BigDecimal("1234.50"));
        when(booking.getTotalAmount()).thenReturn(new BigDecimal("2469.00"));
        when(booking.getBookingDate()).thenReturn(LocalDateTime.now().minusDays(1));

        byte[] pdf = ticketService.generateTicket(booking);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0, "Expected generated PDF bytes to be non-empty");

        // Basic sanity check: PDF header "%PDF" should appear near beginning
        String header = new String(pdf, 0, Math.min(pdf.length, 8));
        assertTrue(header.contains("%PDF"), "Generated content should contain PDF header");
    }

    @Test
    void generateTicket_withNonAsciiCharacters_sanitizesAndProducesPdf() {
        Booking booking = mock(Booking.class);
        when(booking.getBookingReference()).thenReturn("RÉF✓");
        when(booking.getPassengerName()).thenReturn("Jöhn ☺");
        when(booking.getFlightNumber()).thenReturn("AT✓123");
        when(booking.getOriginCity()).thenReturn("Mümbaï");
        when(booking.getDestinationCity()).thenReturn("Đelhi");
        when(booking.getSeatsBooked()).thenReturn(1);

        byte[] pdf = ticketService.generateTicket(booking);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);

        // ensure PDF still valid by attempting to open with PDFBox (light check)
        try (PDDocument doc = PDDocument.load(new ByteArrayInputStream(pdf))) {
            assertEquals(1, doc.getNumberOfPages(), "Expected one page in generated PDF");
        } catch (Exception e) {
            fail("Generated PDF should be readable by PDFBox: " + e.getMessage());
        }
    }

    @Test
    void private_safe_and_sanitize_methods_behaveAsExpected() throws Exception {
        // access private methods via reflection
        Method safeMethod = TicketService.class.getDeclaredMethod("safe", String.class);
        safeMethod.setAccessible(true);
        Object safeNull = safeMethod.invoke(ticketService, (Object) null);
        assertEquals("-", safeNull);

        Object safeVal = safeMethod.invoke(ticketService, "abc");
        assertEquals("abc", safeVal);

        Method sanitizeMethod = TicketService.class.getDeclaredMethod("sanitize", String.class);
        sanitizeMethod.setAccessible(true);
        Object sanitizedNull = sanitizeMethod.invoke(ticketService, (Object) null);
        assertEquals("-", sanitizedNull);

        // include a non-ASCII char and a control char to ensure replacement
        Object sanitized = sanitizeMethod.invoke(ticketService, "A\u20ACB\u0007C"); // contains Euro sign and BEL
        assertTrue(sanitized instanceof String);
        String s = (String) sanitized;
        // Euro sign and BEL should be replaced with '?'
        assertTrue(s.contains("?"));
        // ASCII characters remain
        assertTrue(s.contains("A"));
        assertTrue(s.contains("C"));
    }

    @Test
    void private_writeHeading_and_writeSubHeading_doNotThrow_andAdjustY() throws Exception {
        PDDocument doc = new PDDocument();
        try {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                Method writeHeading = TicketService.class.getDeclaredMethod("writeHeading", PDPageContentStream.class, String.class, float.class, float.class, int.class);
                writeHeading.setAccessible(true);
                float startY = 700f;
                Object res1 = writeHeading.invoke(ticketService, content, "TITLE", 50f, startY, 16);
                assertTrue(res1 instanceof Float);
                float yAfterHeading = (Float) res1;
                assertTrue(yAfterHeading < startY, "Heading should reduce y position");

                Method writeSubHeading = TicketService.class.getDeclaredMethod("writeSubHeading", PDPageContentStream.class, String.class, float.class, float.class, int.class);
                writeSubHeading.setAccessible(true);
                Object res2 = writeSubHeading.invoke(ticketService, content, "SUB", 50f, yAfterHeading, 12);
                assertTrue(res2 instanceof Float);
                float yAfterSub = (Float) res2;
                assertTrue(yAfterSub < yAfterHeading, "Subheading should further reduce y position");
            }
        } finally {
            doc.close();
        }
    }
}

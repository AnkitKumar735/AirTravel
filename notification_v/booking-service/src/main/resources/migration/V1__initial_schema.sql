-- Flyway Migration: Initial schema for booking-service
-- Version: 1
-- Description: Create bookings and notifications tables
-- Note: Generated from JPA entities Booking and Notification
-- MySQL 8+

-- =====================================================================
-- TABLE: bookings
-- Enumerated column expected values (application enforced):
--   travel_class: ECONOMY, BUSINESS, FIRST_CLASS
--   booking_status: CONFIRMED, CANCELLED, PENDING_PAYMENT
--   payment_status: PENDING, COMPLETED, FAILED, REFUNDED, REFUND_PENDING
--   payment_method: CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, DIGITAL_WALLET
-- =====================================================================
CREATE TABLE IF NOT EXISTS bookings (
    booking_id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference       VARCHAR(10) NOT NULL UNIQUE,
    user_id                 BIGINT NOT NULL,
    flight_id               BIGINT NOT NULL,
    passenger_name          VARCHAR(255) NOT NULL,
    passenger_email         VARCHAR(255) NOT NULL,
    passenger_phone         VARCHAR(50),
    seats_booked            INT NOT NULL,
    travel_class            VARCHAR(20) NOT NULL,
    unit_price              DECIMAL(10,2) NOT NULL,
    total_amount            DECIMAL(10,2) NOT NULL,
    booking_status          VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    payment_status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    booking_date            DATETIME(6) NULL,
    cancelled_at            DATETIME(6) NULL,
    payment_method          VARCHAR(30) NULL,
    payment_reference       VARCHAR(100) NULL,
    payment_completed_at    DATETIME(6) NULL,
    flight_number           VARCHAR(50) NULL,
    origin_city             VARCHAR(100) NULL,
    destination_city        VARCHAR(100) NULL,
    departure_time          DATETIME(6) NULL,
    arrival_time            DATETIME(6) NULL,
    original_departure_time DATETIME(6) NULL,
    delay_minutes           INT NULL,
    CONSTRAINT chk_bookings_seats_booked_positive CHECK (seats_booked > 0),
    CONSTRAINT chk_bookings_unit_price_positive CHECK (unit_price > 0),
    CONSTRAINT chk_bookings_total_amount_positive CHECK (total_amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Indexes from @Table(indexes=...)
CREATE INDEX idx_user_bookings ON bookings (user_id, booking_date);
CREATE INDEX idx_booking_reference ON bookings (booking_reference);
CREATE INDEX idx_flight_bookings ON bookings (flight_id, travel_class);

-- =====================================================================
-- TABLE: notifications
-- Enumerated column expected values (application enforced) for type: see NotificationEvent.EventType
-- =====================================================================
CREATE TABLE IF NOT EXISTS notifications (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NULL,
    flight_id   BIGINT NULL,
    booking_id  BIGINT NULL,
    type        VARCHAR(40) NOT NULL,
    title       VARCHAR(120) NULL,
    message     VARCHAR(500) NULL,
    is_read     TINYINT(1) NOT NULL DEFAULT 0,
    created_at  TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notification_user ON notifications (user_id, created_at);

-- Optional (commented) FK suggestions; enable if related schemas present:
-- ALTER TABLE bookings ADD CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id);
-- ALTER TABLE bookings ADD CONSTRAINT fk_bookings_flight FOREIGN KEY (flight_id) REFERENCES flights(flight_id);
-- ALTER TABLE notifications ADD CONSTRAINT fk_notifications_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id);

-- End of V1__initial_schema.sql

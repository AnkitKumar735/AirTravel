-- Create manufacturer_seat_configs table
CREATE TABLE manufacturer_seat_configs (
    manufacturer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    manufacturer VARCHAR(100) NOT NULL UNIQUE,
    economy_seats INT NOT NULL DEFAULT 0,
    business_seats INT NOT NULL DEFAULT 0,
    first_class_seats INT NOT NULL DEFAULT 0,
    total_capacity INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_manufacturer (manufacturer),
    INDEX idx_total_capacity (total_capacity)
);

-- Insert default manufacturer seat configurations (created_at and updated_at will be set automatically)
INSERT INTO manufacturer_seat_configs (manufacturer, economy_seats, business_seats, first_class_seats, total_capacity) VALUES
('Boeing', 150, 20, 8, 178),
('Airbus', 162, 28, 12, 202),
('Embraer', 76, 12, 4, 92),
('Bombardier', 70, 10, 4, 84),
('ATR', 68, 4, 0, 72),
('Cessna', 8, 4, 0, 12),
('Gulfstream', 12, 8, 4, 24),
('Dassault', 10, 6, 2, 18);

-- Add comments for documentation
ALTER TABLE manufacturer_seat_configs
COMMENT = 'Master table for manufacturer-specific seat configurations';

ALTER TABLE manufacturer_seat_configs
MODIFY COLUMN manufacturer VARCHAR(100) NOT NULL UNIQUE COMMENT 'Aircraft manufacturer name (e.g., Boeing, Airbus)',
MODIFY COLUMN economy_seats INT NOT NULL DEFAULT 0 COMMENT 'Number of economy class seats',
MODIFY COLUMN business_seats INT NOT NULL DEFAULT 0 COMMENT 'Number of business class seats',
MODIFY COLUMN first_class_seats INT NOT NULL DEFAULT 0 COMMENT 'Number of first class seats',
MODIFY COLUMN total_capacity INT NOT NULL DEFAULT 0 COMMENT 'Total passenger capacity (auto-calculated)';

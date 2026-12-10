-- museo_phase4.sql : run ONCE in the MySQL Command Line Client
USE museo;

CREATE TABLE IF NOT EXISTS admins (
    admin_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,          -- stores a hash, never the real password
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS museums (
    museum_id     INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    description   TEXT         NOT NULL,
    location      VARCHAR(200) NOT NULL,
    opening_hours VARCHAR(100) NOT NULL,
    contact       VARCHAR(100),
    image_url     VARCHAR(500),
    active        TINYINT(1)   NOT NULL DEFAULT 1,   -- 0 = archived (soft delete)
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS shows (
    show_id     INT AUTO_INCREMENT PRIMARY KEY,
    museum_id   INT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    show_date   DATE NOT NULL,
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    price_adult DECIMAL(8,2) NOT NULL,              -- other categories are calculated from this
    capacity    INT NOT NULL,
    booked      INT NOT NULL DEFAULT 0,
    status      VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, CANCELLED, EXPIRED
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (museum_id) REFERENCES museums(museum_id),
    CHECK (capacity BETWEEN 20 AND 30),
    CHECK (booked >= 0 AND booked <= capacity),
    CHECK (price_adult > 0)
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    show_id        INT NOT NULL,
    adult_qty      INT NOT NULL DEFAULT 0,
    child_qty      INT NOT NULL DEFAULT 0,
    senior_qty     INT NOT NULL DEFAULT 0,
    student_qty    INT NOT NULL DEFAULT 0,
    total_qty      INT NOT NULL,
    total_amount   DECIMAL(10,2) NOT NULL,
    booking_status VARCHAR(12) NOT NULL DEFAULT 'CONFIRMED',   -- CONFIRMED, CANCELLED
    payment_status VARCHAR(15) NOT NULL,                       -- TEST_PAID, TEST_REFUNDED
    payment_method VARCHAR(20) NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (show_id) REFERENCES shows(show_id),
    CHECK (total_qty > 0)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    method     VARCHAR(20) NOT NULL,
    amount     DECIMAL(10,2) NOT NULL,
    status     VARCHAR(15) NOT NULL,
    is_test    TINYINT(1) NOT NULL DEFAULT 1,      -- 1 = simulated demonstration payment
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);

-- ============================================================
-- AROGYA Mental Health Support System
-- SQL Schema (reference only — Hibernate auto-creates tables)
-- ============================================================

CREATE DATABASE IF NOT EXISTS arogya_db;
USE arogya_db;

-- ─── Users ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,
    role        ENUM('USER','COUNSELOR','ADMIN') NOT NULL DEFAULT 'USER',
    age         INT,
    gender      ENUM('MALE','FEMALE','OTHER'),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ─── Counselors ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS counselors (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    specialization  VARCHAR(200) NOT NULL,
    experience      INT          NOT NULL,
    availability    VARCHAR(200),
    user_id         BIGINT       NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ─── Moods ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS moods (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    mood         ENUM('HAPPY','SAD','STRESSED','ANGRY','CALM') NOT NULL,
    note         VARCHAR(500),
    date         DATE,
    stress_level INT NOT NULL,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    user_id      BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ─── Assessments ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS assessments (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    score        INT          NOT NULL,
    result       VARCHAR(50)  NOT NULL,
    test_type    ENUM('ANXIETY','DEPRESSION','STRESS') NOT NULL,
    submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    user_id      BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ─── Appointments ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS appointments (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_date DATETIME     NOT NULL,
    status           ENUM('PENDING','APPROVED','REJECTED','COMPLETED') NOT NULL DEFAULT 'PENDING',
    meeting_link     VARCHAR(500),
    remarks          VARCHAR(1000),
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    user_id          BIGINT NOT NULL,
    counselor_id     BIGINT NOT NULL,
    FOREIGN KEY (user_id)      REFERENCES users(id)      ON DELETE CASCADE,
    FOREIGN KEY (counselor_id) REFERENCES counselors(id) ON DELETE CASCADE
);

-- ─── Community Posts ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS community_posts (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200)  NOT NULL,
    content        TEXT          NOT NULL,
    anonymous_name VARCHAR(100),
    created_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    likes_count    INT DEFAULT 0,
    reports_count  INT DEFAULT 0,
    user_id        BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- ─── Comments ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS comments (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    content    TEXT    NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    post_id    BIGINT  NOT NULL,
    user_id    BIGINT  NOT NULL,
    FOREIGN KEY (post_id) REFERENCES community_posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id)           ON DELETE CASCADE
);

-- ─── Wellness ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS wellness (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT         NOT NULL,
    category    ENUM('MEDITATION','BREATHING','MOTIVATION','SLEEP') NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ─── Sample seed data ─────────────────────────────────────
-- (The DataSeeder.java auto-inserts wellness content on startup)
-- Insert an admin user (password = "admin123" BCrypt hashed):
INSERT IGNORE INTO users (name, email, password, role)
VALUES (
    'Admin',
    'admin@arogya.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'ADMIN'
);

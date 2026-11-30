
-- =====================================================
-- EVENT MANAGEMENT SYSTEM
-- Database schema
-- MySQL 8+
-- =====================================================

CREATE DATABASE IF NOT EXISTS event_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE event_management;


-- =====================================================
-- 1. PARTICIPANTS
-- =====================================================

CREATE TABLE IF NOT EXISTS participants (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                            participant_type ENUM(
                                            'INDIVIDUAL',
                                            'ORGANIZATION'
) NOT NULL,

    name VARCHAR(150) NOT NULL,

    email VARCHAR(150) NOT NULL UNIQUE,

    phone VARCHAR(30) NOT NULL,

    representative_name VARCHAR(150) NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_representative_name
    CHECK (
(participant_type = 'INDIVIDUAL'
 AND representative_name IS NULL)
    OR
(participant_type = 'ORGANIZATION'
 AND representative_name IS NOT NULL
 AND representative_name <> '')
    ),

    INDEX idx_participants_type (participant_type),
    INDEX idx_participants_name (name)

    ) ENGINE = InnoDB;


-- =====================================================
-- 2. USERS
-- =====================================================

CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                     username VARCHAR(50) NOT NULL UNIQUE,

    password_hash VARCHAR(255) NOT NULL,

    role ENUM(
                 'SUPER_ADMIN',
                 'ADMIN',
                 'PARTICIPANT'
             ) NOT NULL,

    participant_id BIGINT NULL UNIQUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_users_role (role),

    CONSTRAINT fk_users_participant
    FOREIGN KEY (participant_id)
    REFERENCES participants(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE

    ) ENGINE = InnoDB;


-- =====================================================
-- 3. EVENTS
-- =====================================================

CREATE TABLE IF NOT EXISTS events (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                      title VARCHAR(200) NOT NULL,

    description TEXT,

    start_time DATETIME NOT NULL,

    end_time DATETIME NOT NULL,

    location VARCHAR(255) NOT NULL,

    capacity INT NOT NULL,

    status ENUM(
                   'UPCOMING',
                   'CANCELLED',
                   'COMPLETED'
               ) NOT NULL DEFAULT 'UPCOMING',

    created_by BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_event_capacity
    CHECK (capacity > 0),

    CONSTRAINT chk_event_time
    CHECK (end_time > start_time),

    CONSTRAINT fk_events_created_by
    FOREIGN KEY (created_by)
    REFERENCES users(id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    INDEX idx_events_start_time (start_time),
    INDEX idx_events_status (status),
    INDEX idx_events_created_by (created_by),
    INDEX idx_events_upcoming (status, start_time)

    ) ENGINE = InnoDB;


-- =====================================================
-- 4. INVITATIONS
-- =====================================================

CREATE TABLE IF NOT EXISTS invitations (
                                           id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                           event_id BIGINT NOT NULL,

                                           participant_id BIGINT NOT NULL,

                                           status ENUM(
                                           'PENDING',
                                           'ACCEPTED',
                                           'DECLINED'
) NOT NULL DEFAULT 'PENDING',

    invited_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    responded_at TIMESTAMP NULL DEFAULT NULL,

    CONSTRAINT fk_invitations_event
    FOREIGN KEY (event_id)
    REFERENCES events(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,

    CONSTRAINT fk_invitations_participant
    FOREIGN KEY (participant_id)
    REFERENCES participants(id)
    ON UPDATE CASCADE
    ON DELETE CASCADE,

    CONSTRAINT uq_event_participant
    UNIQUE (event_id, participant_id),

    INDEX idx_invitations_event (event_id),
    INDEX idx_invitations_participant (participant_id),
    INDEX idx_invitations_status (status),
    INDEX idx_invitations_event_status (event_id, status)

    ) ENGINE = InnoDB;


-- =====================================================
-- END OF SCHEMA
-- =====================================================

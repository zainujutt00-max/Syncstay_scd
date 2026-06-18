-- SyncStay — localhost MySQL (run once in phpMyAdmin / MySQL Workbench / CLI)
-- Connection after setup: localhost:3306, database syncstay, user syncstay, password syncstay

CREATE DATABASE IF NOT EXISTS syncstay
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'syncstay'@'localhost' IDENTIFIED BY 'syncstay';
GRANT ALL PRIVILEGES ON syncstay.* TO 'syncstay'@'localhost';
FLUSH PRIVILEGES;

USE syncstay;

-- === schema (from schema-mysql.sql) ===

CREATE TABLE IF NOT EXISTS admins (
    admin_id            BIGINT       NOT NULL PRIMARY KEY,
    email               VARCHAR(255),
    password            VARCHAR(255),
    display_name        VARCHAR(255),
    hostel_side         VARCHAR(32),
    approved            BOOLEAN      NOT NULL DEFAULT FALSE,
    managed_by_owner_id VARCHAR(64),
    is_account_blocked  BOOLEAN      NOT NULL DEFAULT FALSE,
    block_reason        VARCHAR(512),
    blocked_at          VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS students (
    student_id                 VARCHAR(64)   NOT NULL PRIMARY KEY,
    name                       VARCHAR(255),
    email                      VARCHAR(255),
    phone_number               VARCHAR(64),
    age                        INT           NOT NULL DEFAULT 0,
    gender                     VARCHAR(32),
    department                 VARCHAR(128),
    password                   VARCHAR(255),
    skills                     VARCHAR(2000),
    skills_to_teach            VARCHAR(2000),
    skills_to_learn            VARCHAR(2000),
    sleep_schedule             VARCHAR(64),
    study_hours_per_day        INT           NOT NULL DEFAULT 0,
    cleanliness_level          INT           NOT NULL DEFAULT 0,
    noise_tolerance            INT           NOT NULL DEFAULT 0,
    guest_policy               VARCHAR(32),
    smoker                     BOOLEAN       NOT NULL DEFAULT FALSE,
    drinker                    BOOLEAN       NOT NULL DEFAULT FALSE,
    cultural_preference        VARCHAR(64),
    hostel_fee_due             DOUBLE        NOT NULL DEFAULT 0,
    hostel_fee_paid            DOUBLE        NOT NULL DEFAULT 0,
    last_payment_date          VARCHAR(32),
    payment_method             VARCHAR(64),
    payment_ledger_normalized  BOOLEAN       NOT NULL DEFAULT TRUE,
    assigned_room_id           VARCHAR(64),
    roommate_id                VARCHAR(64),
    profile_completed          BOOLEAN       NOT NULL DEFAULT FALSE,
    quiz_completed             BOOLEAN       NOT NULL DEFAULT FALSE,
    budget                     DOUBLE        NOT NULL DEFAULT 0,
    preferred_location         VARCHAR(512),
    requires_ac                BOOLEAN       NOT NULL DEFAULT FALSE,
    requires_attached_bath     BOOLEAN       NOT NULL DEFAULT FALSE,
    requires_wifi              BOOLEAN       NOT NULL DEFAULT FALSE,
    requires_furnished         BOOLEAN       NOT NULL DEFAULT FALSE,
    requires_kitchen           BOOLEAN       NOT NULL DEFAULT FALSE,
    requires_laundry           BOOLEAN       NOT NULL DEFAULT FALSE,
    account_blocked            BOOLEAN       NOT NULL DEFAULT FALSE,
    block_reason               VARCHAR(512),
    blocked_at                 VARCHAR(64),
    payment_status             VARCHAR(32),
    outstanding_balance        DOUBLE        NOT NULL DEFAULT 0,
    payment_verified           BOOLEAN       NOT NULL DEFAULT FALSE,
    assignment_status          VARCHAR(32),
    is_account_blocked         BOOLEAN       NOT NULL DEFAULT FALSE,
    last_left_room_id          VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS buildings (
    building_id       VARCHAR(64)  NOT NULL PRIMARY KEY,
    building_name     VARCHAR(255),
    hostel_side       VARCHAR(32),
    total_floors      INT          NOT NULL DEFAULT 0,
    rooms_per_floor   INT          NOT NULL DEFAULT 0,
    assigned_admin_id VARCHAR(64),
    owner_id          VARCHAR(64),
    location          VARCHAR(512),
    approval_status   VARCHAR(32)  DEFAULT 'approved',
    assigned_type     VARCHAR(64),
    rent_per_month    DOUBLE       NOT NULL DEFAULT 25000,
    hostel_image_url  VARCHAR(512),
    paper_image_url   VARCHAR(512),
    rejection_reason  VARCHAR(512),
    created_at        VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS rooms (
    room_id                VARCHAR(64)  NOT NULL PRIMARY KEY,
    building_id            VARCHAR(64),
    block_name             VARCHAR(128),
    floor_number           INT          NOT NULL DEFAULT 0,
    room_number            VARCHAR(32),
    capacity               INT          NOT NULL DEFAULT 2,
    room_type              VARCHAR(64),
    has_attached_bathroom  BOOLEAN      NOT NULL DEFAULT FALSE,
    has_ac                 BOOLEAN      NOT NULL DEFAULT FALSE,
    has_wifi               BOOLEAN      NOT NULL DEFAULT FALSE,
    has_furnished          BOOLEAN      NOT NULL DEFAULT FALSE,
    has_kitchen            BOOLEAN      NOT NULL DEFAULT FALSE,
    has_laundry            BOOLEAN      NOT NULL DEFAULT FALSE,
    monthly_price_per_bed  DOUBLE       NOT NULL DEFAULT 0,
    hostel_side            VARCHAR(32),
    current_occupancy      INT          NOT NULL DEFAULT 0,
    occupants_csv          VARCHAR(512),
    status                 VARCHAR(32)
);

CREATE TABLE IF NOT EXISTS hostel_join_requests (
    request_id      VARCHAR(128) NOT NULL PRIMARY KEY,
    building_id     VARCHAR(64),
    student_id      VARCHAR(64),
    admin_id        VARCHAR(64),
    hostel_type     VARCHAR(32),
    status          VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    admin_to_owner  BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS roommate_requests (
    request_id           VARCHAR(128) NOT NULL PRIMARY KEY,
    sender_id            VARCHAR(64),
    receiver_id          VARCHAR(64),
    sender_name          VARCHAR(255),
    compatibility_score  DOUBLE       NOT NULL DEFAULT 0,
    status               VARCHAR(32)  NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS skill_requests (
    request_id   VARCHAR(128) NOT NULL PRIMARY KEY,
    sender_id    VARCHAR(64),
    receiver_id  VARCHAR(64),
    sender_name  VARCHAR(255),
    skill_name   VARCHAR(255),
    mode         VARCHAR(16),
    status       VARCHAR(32)  NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS room_preference_requests (
    request_id    VARCHAR(128) NOT NULL PRIMARY KEY,
    student_id    VARCHAR(64),
    student_name  VARCHAR(255),
    room_id       VARCHAR(64),
    building_id   VARCHAR(64),
    requested_at  VARCHAR(64),
    status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE IF NOT EXISTS owners (
    owner_id             VARCHAR(64)  NOT NULL PRIMARY KEY,
    email                VARCHAR(255),
    password             VARCHAR(255),
    display_name         VARCHAR(255),
    created_by_admin     BOOLEAN      NOT NULL DEFAULT FALSE,
    is_account_blocked   BOOLEAN      NOT NULL DEFAULT FALSE,
    block_reason         VARCHAR(512),
    blocked_at           VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id        VARCHAR(128) NOT NULL PRIMARY KEY,
    user_id           VARCHAR(255),
    room_id           VARCHAR(64),
    payment_method    VARCHAR(64),
    amount            DOUBLE       NOT NULL DEFAULT 0,
    status            VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    timestamp         TIMESTAMP NULL,
    card_last4_digits VARCHAR(8),
    kind              VARCHAR(32),
    hostel_id         VARCHAR(64),
    admin_share       DOUBLE       NOT NULL DEFAULT 0,
    owner_share       DOUBLE       NOT NULL DEFAULT 0,
    owner_id          VARCHAR(255),
    fee_month         VARCHAR(7)
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id VARCHAR(128) NOT NULL PRIMARY KEY,
    title           VARCHAR(255),
    message         VARCHAR(2000),
    type            VARCHAR(32),
    target_user_id  VARCHAR(255),
    timestamp       TIMESTAMP NULL,
    is_read         BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS unblock_requests (
    request_id   VARCHAR(128) NOT NULL PRIMARY KEY,
    student_id   VARCHAR(64),
    student_name VARCHAR(255),
    message      VARCHAR(2000),
    target_role  VARCHAR(32),
    requested_at TIMESTAMP NULL,
    status       VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    admin_note   VARCHAR(512),
    warden_id    VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS hostel_reviews (
    review_id    VARCHAR(128) NOT NULL PRIMARY KEY,
    student_id   VARCHAR(64),
    student_name VARCHAR(255),
    hostel_id    VARCHAR(64),
    hostel_name  VARCHAR(255),
    rating       INT          NOT NULL DEFAULT 5,
    comment      VARCHAR(2000),
    created_at   TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS meta (
    meta_key   VARCHAR(64)  NOT NULL PRIMARY KEY,
    meta_value VARCHAR(512)
);

CREATE TABLE IF NOT EXISTS hostel_registration_requests (
    request_id        VARCHAR(128) NOT NULL PRIMARY KEY,
    owner_id          VARCHAR(64),
    owner_name        VARCHAR(255),
    owner_email       VARCHAR(255),
    building_name     VARCHAR(255),
    hostel_side       VARCHAR(32),
    floors            INT          NOT NULL DEFAULT 1,
    rooms_per_floor   INT          NOT NULL DEFAULT 4,
    location          VARCHAR(512),
    rent_per_month    DOUBLE       NOT NULL DEFAULT 25000,
    status            VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    floor_room_layout VARCHAR(512)
);

INSERT INTO meta (meta_key, meta_value)
SELECT 'schema_version', '2'
WHERE NOT EXISTS (SELECT 1 FROM meta WHERE meta_key = 'schema_version');

INSERT INTO meta (meta_key, meta_value)
SELECT 'app_name', 'SyncStay'
WHERE NOT EXISTS (SELECT 1 FROM meta WHERE meta_key = 'app_name');

-- ============================================================
-- Instalk Chat Application Database
-- MySQL 8.0+
-- Schema khớp với JPA entities (group_chats, group_chat_members, messages DIRECT/GROUP)
-- ============================================================

DROP DATABASE IF EXISTS instalk;
CREATE DATABASE instalk CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE instalk;

-- ============================================================
-- 1. TABLE: users
-- ============================================================
CREATE TABLE users (
    user_id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    username              VARCHAR(50)  NOT NULL UNIQUE,
    email                 VARCHAR(100) NOT NULL UNIQUE,
    password_hash         VARCHAR(255) NULL,
    google_id             VARCHAR(128) NULL UNIQUE,
    avatar_url            VARCHAR(255) NULL,
    role                  ENUM('USER','ADMIN','AI') NOT NULL DEFAULT 'USER',
    status                ENUM('ACTIVE','LOCKED','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until          DATETIME NULL,
    is_online             BOOLEAN NOT NULL DEFAULT FALSE,
    created_at            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            DATETIME NULL ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================================
-- 2. TABLE: password_reset_tokens
-- ============================================================
CREATE TABLE password_reset_tokens (
    token_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    token       VARCHAR(255) NOT NULL UNIQUE,
    expires_at  DATETIME NOT NULL,
    is_used     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- 3. TABLE: group_chats  (tên bảng khớp với @Table(name="group_chats"))
-- ============================================================
CREATE TABLE group_chats (
    group_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_name  VARCHAR(100) NOT NULL,
    created_by  BIGINT NOT NULL,
    owner_id    BIGINT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gc_creator FOREIGN KEY (created_by) REFERENCES users(user_id),
    CONSTRAINT fk_gc_owner   FOREIGN KEY (owner_id)   REFERENCES users(user_id)
);

-- ============================================================
-- 4. TABLE: group_chat_members  (tên bảng khớp với @Table(name="group_chat_members"))
-- ============================================================
CREATE TABLE group_chat_members (
    member_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_id    BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    member_role ENUM('MEMBER','GROUP_ADMIN') NOT NULL DEFAULT 'MEMBER',
    joined_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gcm_group FOREIGN KEY (group_id)  REFERENCES group_chats(group_id) ON DELETE CASCADE,
    CONSTRAINT fk_gcm_user  FOREIGN KEY (user_id)   REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_gcm_group_user UNIQUE (group_id, user_id)
);

-- ============================================================
-- 5. TABLE: messages
-- Khớp với Message entity: chat_type DIRECT/GROUP, sender_id, receiver_id (DIRECT),
-- group_id (GROUP), is_deleted, deleted_by, deleted_at, edited_at
-- ============================================================
CREATE TABLE messages (
    message_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    chat_type       ENUM('DIRECT','GROUP') NOT NULL,
    sender_id       BIGINT NOT NULL,
    receiver_id     BIGINT NULL,           -- chỉ dùng khi chat_type = DIRECT
    group_id        BIGINT NULL,           -- chỉ dùng khi chat_type = GROUP
    content         TEXT,
    status          ENUM('SENT','DELIVERED','READ') NOT NULL DEFAULT 'SENT',
    is_ai_triggered BOOLEAN NOT NULL DEFAULT FALSE,
    is_deleted      BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_by      BIGINT NULL,
    deleted_at      DATETIME NULL,
    edited_at       DATETIME NULL,         -- NULL nếu chưa chỉnh sửa
    sent_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msg_sender   FOREIGN KEY (sender_id)   REFERENCES users(user_id),
    CONSTRAINT fk_msg_receiver FOREIGN KEY (receiver_id) REFERENCES users(user_id),
    CONSTRAINT fk_msg_group    FOREIGN KEY (group_id)    REFERENCES group_chats(group_id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_deleted_by FOREIGN KEY (deleted_by) REFERENCES users(user_id)
);

-- ============================================================
-- 6. TABLE: message_attachments
-- ============================================================
CREATE TABLE message_attachments (
    attachment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message_id    BIGINT NOT NULL,
    file_url      VARCHAR(255) NOT NULL,
    file_type     ENUM('IMAGE','FILE') NOT NULL DEFAULT 'IMAGE',
    file_size     BIGINT NULL,
    uploaded_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_att_message FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE
);

-- ============================================================
-- 7. TABLE: notifications
-- ============================================================
CREATE TABLE notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(150) NOT NULL,
    content         TEXT NOT NULL,
    type            ENUM('SYSTEM','PERSONAL') NOT NULL,
    target_group    ENUM('ALL','USER','ADMIN','AI') NOT NULL DEFAULT 'ALL',
    status          ENUM('ACTIVE','DRAFT','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
    created_by      BIGINT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_creator FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- ============================================================
-- 8. TABLE: notification_recipients
-- ============================================================
CREATE TABLE notification_recipients (
    recipient_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    notification_id BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    read_at         DATETIME NULL,
    CONSTRAINT fk_nr_notification FOREIGN KEY (notification_id) REFERENCES notifications(notification_id) ON DELETE CASCADE,
    CONSTRAINT fk_nr_user         FOREIGN KEY (user_id)         REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- 9. TABLE: audit_logs
-- ============================================================
CREATE TABLE audit_logs (
    log_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT NULL,
    action_type  VARCHAR(50) NOT NULL,
    description  VARCHAR(255) NULL,
    ip_address   VARCHAR(45) NULL,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- ============================================================
-- SAMPLE DATA
-- ============================================================

-- users (password = "Password1" hashed with BCrypt $2a$10$...)
INSERT INTO users (username, email, password_hash, role, status, is_online) VALUES
('admin01',      'admin@instalk.com',  '$2a$10$7QxW1FVzR9Y1cHkXnX9.R.uwkYEqbVzOhJ5ZPmQvBHBrkFmpBi/u2', 'ADMIN', 'ACTIVE', FALSE),
('AI Assistant', 'ai@instalk.system',  NULL,                                                              'AI',    'ACTIVE', TRUE),
('an_nguyen',    'an@example.com',     '$2a$10$7QxW1FVzR9Y1cHkXnX9.R.uwkYEqbVzOhJ5ZPmQvBHBrkFmpBi/u2', 'USER',  'ACTIVE', FALSE),
('binh_tran',    'binh@example.com',   '$2a$10$7QxW1FVzR9Y1cHkXnX9.R.uwkYEqbVzOhJ5ZPmQvBHBrkFmpBi/u2', 'USER',  'ACTIVE', FALSE),
('chi_le',       'chi@example.com',    '$2a$10$7QxW1FVzR9Y1cHkXnX9.R.uwkYEqbVzOhJ5ZPmQvBHBrkFmpBi/u2', 'USER',  'ACTIVE', FALSE),
('duc_pham',     'duc@example.com',    '$2a$10$7QxW1FVzR9Y1cHkXnX9.R.uwkYEqbVzOhJ5ZPmQvBHBrkFmpBi/u2', 'USER',  'LOCKED', FALSE);

-- group_chats
INSERT INTO group_chats (group_name, created_by, owner_id) VALUES
('Frontend Team', 3, 3);   -- an_nguyen là chủ phòng

-- group_chat_members
INSERT INTO group_chat_members (group_id, user_id, member_role) VALUES
(1, 3, 'GROUP_ADMIN'),  -- an_nguyen
(1, 4, 'MEMBER'),       -- binh_tran
(1, 5, 'MEMBER');       -- chi_le

-- messages (DIRECT: an_nguyen <-> binh_tran)
INSERT INTO messages (chat_type, sender_id, receiver_id, content, status) VALUES
('DIRECT', 3, 4, 'Chào Bình, tối nay có rảnh không?', 'READ'),
('DIRECT', 4, 3, 'Có, có chuyện gì vậy?', 'DELIVERED');

-- messages (GROUP: Frontend Team)
INSERT INTO messages (chat_type, sender_id, group_id, content, status) VALUES
('GROUP', 3, 1, 'Mọi người ơi, mai họp lúc 9h nhé', 'DELIVERED'),
('GROUP', 5, 1, 'Ok mình sẽ có mặt', 'SENT');

DROP TABLE IF EXISTS ch_report;
DROP TABLE IF EXISTS ch_notification;
DROP TABLE IF EXISTS ch_review;
DROP TABLE IF EXISTS ch_completion_proof;
DROP TABLE IF EXISTS ch_task_status_log;
DROP TABLE IF EXISTS ch_task_order;
DROP TABLE IF EXISTS ch_task;
DROP TABLE IF EXISTS ch_user;

CREATE TABLE ch_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_no VARCHAR(32) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    college VARCHAR(128),
    phone_ciphertext VARBINARY(255),
    phone_masked VARCHAR(32),
    email VARCHAR(128),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    campus_verified TINYINT NOT NULL DEFAULT 0,
    credit_score INT NOT NULL DEFAULT 100,
    completed_task_count INT NOT NULL DEFAULT 0,
    positive_review_count INT NOT NULL DEFAULT 0,
    negative_review_count INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_student_no UNIQUE (student_no)
);

CREATE TABLE ch_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    requester_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(32) NOT NULL,
    location VARCHAR(128),
    expected_time DATETIME,
    reward DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    business_status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    audit_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    view_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_task_requester FOREIGN KEY (requester_id) REFERENCES ch_user(id)
);

CREATE TABLE ch_task_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    order_status VARCHAR(20) NOT NULL DEFAULT 'ACCEPTED',
    accepted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    provider_complete_at DATETIME,
    requester_confirm_at DATETIME,
    cancelled_at DATETIME,
    cancel_by BIGINT,
    cancel_reason VARCHAR(255),
    dispute_reason VARCHAR(255),
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_task FOREIGN KEY (task_id) REFERENCES ch_task(id),
    CONSTRAINT fk_order_provider FOREIGN KEY (provider_id) REFERENCES ch_user(id)
);

CREATE TABLE ch_task_status_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    order_id BIGINT,
    from_status VARCHAR(20),
    to_status VARCHAR(20) NOT NULL,
    action_type VARCHAR(32) NOT NULL,
    operator_id BIGINT NOT NULL,
    operator_role VARCHAR(20) NOT NULL,
    action_remark VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_status_log_task FOREIGN KEY (task_id) REFERENCES ch_task(id),
    CONSTRAINT fk_status_log_order FOREIGN KEY (order_id) REFERENCES ch_task_order(id)
);

CREATE TABLE ch_completion_proof (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    proof_type VARCHAR(20) NOT NULL,
    storage_url VARCHAR(255),
    content_text TEXT,
    sort_no INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_proof_order FOREIGN KEY (order_id) REFERENCES ch_task_order(id),
    CONSTRAINT fk_proof_provider FOREIGN KEY (provider_id) REFERENCES ch_user(id)
);

CREATE TABLE ch_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    task_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    reviewee_id BIGINT NOT NULL,
    direction VARCHAR(32) NOT NULL,
    rating TINYINT NOT NULL,
    content VARCHAR(500),
    is_visible TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES ch_task_order(id),
    CONSTRAINT fk_review_task FOREIGN KEY (task_id) REFERENCES ch_task(id),
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES ch_user(id),
    CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES ch_user(id),
    CONSTRAINT uk_review_order_reviewer UNIQUE (order_id, reviewer_id)
);

CREATE TABLE ch_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    receiver_id BIGINT NOT NULL,
    sender_id BIGINT,
    notification_type VARCHAR(32) NOT NULL,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(500) NOT NULL,
    related_type VARCHAR(32),
    related_id BIGINT,
    is_read TINYINT NOT NULL DEFAULT 0,
    read_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_receiver FOREIGN KEY (receiver_id) REFERENCES ch_user(id),
    CONSTRAINT fk_notification_sender FOREIGN KEY (sender_id) REFERENCES ch_user(id)
);

CREATE TABLE ch_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL,
    target_id BIGINT NOT NULL,
    reason_type VARCHAR(32) NOT NULL,
    reason_detail VARCHAR(500),
    report_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    handler_id BIGINT,
    handle_result VARCHAR(500),
    handled_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES ch_user(id),
    CONSTRAINT fk_report_handler FOREIGN KEY (handler_id) REFERENCES ch_user(id)
);

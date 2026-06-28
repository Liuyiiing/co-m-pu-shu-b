# ER 图与建表 SQL

## 1. 设计目标

本数据库设计服务于 CampusHub 首版 MVP，重点支撑以下闭环：

1. 用户注册与登录
2. 任务发布、浏览与筛选
3. 接单与状态流转
4. 完成凭证与确认完成
5. 双向评价与信用展示
6. 通知与举报治理

## 2. 核心实体与关系

```mermaid
erDiagram
    CH_USER ||--o{ CH_TASK : publishes
    CH_USER ||--o{ CH_TASK_ORDER : accepts
    CH_TASK ||--o{ CH_TASK_ORDER : generates
    CH_TASK ||--o{ CH_TASK_STATUS_LOG : records
    CH_TASK_ORDER ||--o{ CH_COMPLETION_PROOF : owns
    CH_TASK_ORDER ||--o{ CH_REVIEW : gets
    CH_USER ||--o{ CH_REVIEW : writes
    CH_USER ||--o{ CH_NOTIFICATION : receives
    CH_USER ||--o{ CH_REPORT : submits
    CH_USER ||--o{ CH_REPORT : handles
```

关系说明：

1. 一个用户可以发布多条任务。
2. 一个任务在历史上可以产生多条接单记录，但任一时刻只允许一个有效执行订单。
3. 一个任务会产生多条状态日志。
4. 一个订单可提交多条完成凭证。
5. 一个订单最多允许双方各评价一次。
6. 举报采用通用目标建模，不为每种被举报对象单独建表。

## 3. 表设计总览

| 表名 | 作用 | 对应模块 |
| --- | --- | --- |
| `ch_user` | 用户基础信息、认证字段、信用汇总字段 | 用户与认证、评价与信用 |
| `ch_task` | 任务本体信息 | 任务模块 |
| `ch_task_order` | 接单履约关系 | 接单与状态流转 |
| `ch_task_status_log` | 任务状态变更日志 | 接单与状态流转 |
| `ch_completion_proof` | 完成凭证 | 接单与状态流转 |
| `ch_review` | 双向评价明细 | 评价与信用 |
| `ch_notification` | 站内通知 | 通知 |
| `ch_report` | 举报与审核 | 举报与审核 |

## 4. 详细表设计

### 4.1 `ch_user`

```text
主键：id
唯一键：student_no
```

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `student_no` | `VARCHAR(32)` | 是 | 学号 / 校内唯一标识 |
| `password_hash` | `VARCHAR(255)` | 是 | BCrypt 等算法产生的密码摘要 |
| `nickname` | `VARCHAR(64)` | 是 | 昵称 |
| `college` | `VARCHAR(128)` | 否 | 学院 |
| `phone_ciphertext` | `VARBINARY(255)` | 否 | 应用层加密后的手机号 |
| `phone_masked` | `VARCHAR(32)` | 否 | 脱敏手机号，如 `138****0000` |
| `email` | `VARCHAR(128)` | 否 | 邮箱 |
| `role` | `VARCHAR(20)` | 是 | `USER` / `ADMIN` |
| `campus_verified` | `TINYINT(1)` | 是 | 是否通过校内认证 |
| `credit_score` | `INT` | 是 | 信用分汇总 |
| `completed_task_count` | `INT` | 是 | 已完成任务数 |
| `positive_review_count` | `INT` | 是 | 正向评价数 |
| `negative_review_count` | `INT` | 是 | 负向评价数 |
| `status` | `VARCHAR(20)` | 是 | 用户状态 |
| `created_at` | `DATETIME` | 是 | 创建时间 |
| `updated_at` | `DATETIME` | 是 | 更新时间 |
| `is_deleted` | `TINYINT(1)` | 是 | 逻辑删除 |

索引设计：

1. `uk_user_student_no(student_no)`：登录和注册唯一校验。
2. `idx_user_role_status(role, status)`：管理员列表和权限检查。

### 4.2 `ch_task`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `requester_id` | `BIGINT` | 是 | 发布者用户 ID |
| `title` | `VARCHAR(128)` | 是 | 标题 |
| `description` | `TEXT` | 是 | 描述 |
| `category` | `VARCHAR(32)` | 是 | 分类 |
| `location` | `VARCHAR(128)` | 否 | 地点 |
| `expected_time` | `DATETIME` | 否 | 期望完成时间 |
| `reward` | `DECIMAL(10,2)` | 是 | 报酬 |
| `business_status` | `VARCHAR(20)` | 是 | 业务状态 |
| `audit_status` | `VARCHAR(20)` | 是 | 审核状态 |
| `view_count` | `INT` | 是 | 浏览量 |
| `created_at` | `DATETIME` | 是 | 创建时间 |
| `updated_at` | `DATETIME` | 是 | 更新时间 |
| `is_deleted` | `TINYINT(1)` | 是 | 逻辑删除 |

索引设计：

1. `idx_task_requester(requester_id)`：查询我发布的任务。
2. `idx_task_category_status_created(category, business_status, created_at)`：任务大厅分页筛选。
3. `idx_task_audit_status(audit_status, business_status)`：审核和上线控制。

### 4.3 `ch_task_order`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `task_id` | `BIGINT` | 是 | 任务 ID |
| `provider_id` | `BIGINT` | 是 | 接单用户 ID |
| `order_status` | `VARCHAR(20)` | 是 | 接单记录状态 |
| `accepted_at` | `DATETIME` | 是 | 接单时间 |
| `provider_complete_at` | `DATETIME` | 否 | 提交完成时间 |
| `requester_confirm_at` | `DATETIME` | 否 | 需求方确认时间 |
| `cancelled_at` | `DATETIME` | 否 | 取消时间 |
| `cancel_by` | `BIGINT` | 否 | 取消人 ID |
| `cancel_reason` | `VARCHAR(255)` | 否 | 取消原因 |
| `dispute_reason` | `VARCHAR(255)` | 否 | 争议原因 |
| `version` | `INT` | 是 | 乐观锁版本号 |
| `created_at` | `DATETIME` | 是 | 创建时间 |
| `updated_at` | `DATETIME` | 是 | 更新时间 |

索引设计：

1. `idx_order_task(task_id)`：按任务查订单。
2. `idx_order_provider_status(provider_id, order_status)`：查询我接的任务。
3. `idx_order_task_status(task_id, order_status)`：查找某任务当前有效订单。

### 4.4 `ch_task_status_log`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `task_id` | `BIGINT` | 是 | 任务 ID |
| `order_id` | `BIGINT` | 否 | 订单 ID |
| `from_status` | `VARCHAR(20)` | 否 | 原状态 |
| `to_status` | `VARCHAR(20)` | 是 | 新状态 |
| `action_type` | `VARCHAR(32)` | 是 | 动作类型 |
| `operator_id` | `BIGINT` | 是 | 操作者 ID |
| `operator_role` | `VARCHAR(20)` | 是 | 操作者角色 |
| `action_remark` | `VARCHAR(255)` | 否 | 补充说明 |
| `created_at` | `DATETIME` | 是 | 创建时间 |

索引设计：

1. `idx_status_log_task_created(task_id, created_at)`：查看任务状态轨迹。
2. `idx_status_log_order(order_id)`：查看订单履约轨迹。

### 4.5 `ch_completion_proof`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `order_id` | `BIGINT` | 是 | 订单 ID |
| `provider_id` | `BIGINT` | 是 | 提交者 |
| `proof_type` | `VARCHAR(20)` | 是 | `IMAGE` / `TEXT` / `FILE` |
| `storage_url` | `VARCHAR(255)` | 否 | OSS 地址 |
| `content_text` | `TEXT` | 否 | 文字说明 |
| `sort_no` | `INT` | 是 | 顺序号 |
| `created_at` | `DATETIME` | 是 | 创建时间 |

### 4.6 `ch_review`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `order_id` | `BIGINT` | 是 | 订单 ID |
| `task_id` | `BIGINT` | 是 | 任务 ID |
| `reviewer_id` | `BIGINT` | 是 | 评价者 ID |
| `reviewee_id` | `BIGINT` | 是 | 被评价者 ID |
| `direction` | `VARCHAR(32)` | 是 | 评价方向 |
| `rating` | `TINYINT` | 是 | 1-5 星 |
| `content` | `VARCHAR(500)` | 否 | 评价内容 |
| `is_visible` | `TINYINT(1)` | 是 | 是否公开 |
| `created_at` | `DATETIME` | 是 | 创建时间 |
| `updated_at` | `DATETIME` | 是 | 更新时间 |

索引设计：

1. `uk_review_order_reviewer(order_id, reviewer_id)`：防止重复评价。
2. `idx_review_reviewee_created(reviewee_id, created_at)`：按用户查询评价历史。

### 4.7 `ch_notification`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `receiver_id` | `BIGINT` | 是 | 接收者 |
| `sender_id` | `BIGINT` | 否 | 发送者，可为空表示系统 |
| `notification_type` | `VARCHAR(32)` | 是 | 通知类型 |
| `title` | `VARCHAR(128)` | 是 | 标题 |
| `content` | `VARCHAR(500)` | 是 | 内容 |
| `related_type` | `VARCHAR(32)` | 否 | 关联资源类型 |
| `related_id` | `BIGINT` | 否 | 关联资源 ID |
| `is_read` | `TINYINT(1)` | 是 | 是否已读 |
| `read_at` | `DATETIME` | 否 | 已读时间 |
| `created_at` | `DATETIME` | 是 | 创建时间 |

### 4.8 `ch_report`

| 字段名 | 类型 | 非空 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | 是 | 主键 |
| `reporter_id` | `BIGINT` | 是 | 举报人 |
| `target_type` | `VARCHAR(20)` | 是 | `TASK` / `REVIEW` / `USER` |
| `target_id` | `BIGINT` | 是 | 举报目标 ID |
| `reason_type` | `VARCHAR(32)` | 是 | 举报原因 |
| `reason_detail` | `VARCHAR(500)` | 否 | 补充说明 |
| `report_status` | `VARCHAR(20)` | 是 | 举报状态 |
| `handler_id` | `BIGINT` | 否 | 管理员 ID |
| `handle_result` | `VARCHAR(500)` | 否 | 处理结果 |
| `handled_at` | `DATETIME` | 否 | 处理时间 |
| `created_at` | `DATETIME` | 是 | 创建时间 |
| `updated_at` | `DATETIME` | 是 | 更新时间 |

## 5. 建表 SQL 草案

```sql
CREATE TABLE ch_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_no VARCHAR(32) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    college VARCHAR(128) NULL,
    phone_ciphertext VARBINARY(255) NULL,
    phone_masked VARCHAR(32) NULL,
    email VARCHAR(128) NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    campus_verified TINYINT(1) NOT NULL DEFAULT 0,
    credit_score INT NOT NULL DEFAULT 100,
    completed_task_count INT NOT NULL DEFAULT 0,
    positive_review_count INT NOT NULL DEFAULT 0,
    negative_review_count INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_student_no UNIQUE (student_no),
    INDEX idx_user_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    requester_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(32) NOT NULL,
    location VARCHAR(128) NULL,
    expected_time DATETIME NULL,
    reward DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    business_status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    audit_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    view_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_task_requester FOREIGN KEY (requester_id) REFERENCES ch_user(id),
    INDEX idx_task_requester (requester_id),
    INDEX idx_task_category_status_created (category, business_status, created_at),
    INDEX idx_task_audit_status (audit_status, business_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_task_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    order_status VARCHAR(20) NOT NULL DEFAULT 'ACCEPTED',
    accepted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    provider_complete_at DATETIME NULL,
    requester_confirm_at DATETIME NULL,
    cancelled_at DATETIME NULL,
    cancel_by BIGINT NULL,
    cancel_reason VARCHAR(255) NULL,
    dispute_reason VARCHAR(255) NULL,
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_task FOREIGN KEY (task_id) REFERENCES ch_task(id),
    CONSTRAINT fk_order_provider FOREIGN KEY (provider_id) REFERENCES ch_user(id),
    INDEX idx_order_task (task_id),
    INDEX idx_order_provider_status (provider_id, order_status),
    INDEX idx_order_task_status (task_id, order_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_task_status_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    order_id BIGINT NULL,
    from_status VARCHAR(20) NULL,
    to_status VARCHAR(20) NOT NULL,
    action_type VARCHAR(32) NOT NULL,
    operator_id BIGINT NOT NULL,
    operator_role VARCHAR(20) NOT NULL,
    action_remark VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_status_log_task FOREIGN KEY (task_id) REFERENCES ch_task(id),
    CONSTRAINT fk_status_log_order FOREIGN KEY (order_id) REFERENCES ch_task_order(id),
    INDEX idx_status_log_task_created (task_id, created_at),
    INDEX idx_status_log_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_completion_proof (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    proof_type VARCHAR(20) NOT NULL,
    storage_url VARCHAR(255) NULL,
    content_text TEXT NULL,
    sort_no INT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_proof_order FOREIGN KEY (order_id) REFERENCES ch_task_order(id),
    CONSTRAINT fk_proof_provider FOREIGN KEY (provider_id) REFERENCES ch_user(id),
    INDEX idx_proof_order_sort (order_id, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    task_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    reviewee_id BIGINT NOT NULL,
    direction VARCHAR(32) NOT NULL,
    rating TINYINT NOT NULL,
    content VARCHAR(500) NULL,
    is_visible TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES ch_task_order(id),
    CONSTRAINT fk_review_task FOREIGN KEY (task_id) REFERENCES ch_task(id),
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES ch_user(id),
    CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES ch_user(id),
    CONSTRAINT uk_review_order_reviewer UNIQUE (order_id, reviewer_id),
    INDEX idx_review_reviewee_created (reviewee_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    receiver_id BIGINT NOT NULL,
    sender_id BIGINT NULL,
    notification_type VARCHAR(32) NOT NULL,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(500) NOT NULL,
    related_type VARCHAR(32) NULL,
    related_id BIGINT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    read_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_receiver FOREIGN KEY (receiver_id) REFERENCES ch_user(id),
    CONSTRAINT fk_notification_sender FOREIGN KEY (sender_id) REFERENCES ch_user(id),
    INDEX idx_notification_receiver_read_created (receiver_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ch_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL,
    target_id BIGINT NOT NULL,
    reason_type VARCHAR(32) NOT NULL,
    reason_detail VARCHAR(500) NULL,
    report_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    handler_id BIGINT NULL,
    handle_result VARCHAR(500) NULL,
    handled_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES ch_user(id),
    CONSTRAINT fk_report_handler FOREIGN KEY (handler_id) REFERENCES ch_user(id),
    INDEX idx_report_target (target_type, target_id),
    INDEX idx_report_status_created (report_status, created_at),
    INDEX idx_report_reporter (reporter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 6. 索引设计说明

| 场景 | 索引 | 原因 |
| --- | --- | --- |
| 登录 | `uk_user_student_no` | 学号登录与注册去重 |
| 任务大厅筛选 | `idx_task_category_status_created` | 支持分类、状态、按时间排序的分页列表 |
| 我的发布 / 我的接单 | `idx_task_requester`、`idx_order_provider_status` | 高频个人中心查询 |
| 当前有效订单查询 | `idx_order_task_status` | 接单时快速判断是否已有有效执行者 |
| 状态轨迹查询 | `idx_status_log_task_created` | 展示任务时间线 |
| 用户通知中心 | `idx_notification_receiver_read_created` | 支持分页与未读筛选 |
| 评价历史 | `idx_review_reviewee_created` | 查看被评价用户信用详情 |

## 7. 隐私数据处理

1. `password_hash` 必须使用强哈希算法存储，例如 BCrypt，绝不保存明文密码。
2. 手机号建议在应用层加密后存入 `phone_ciphertext`，同时保存 `phone_masked` 供页面展示。
3. 页面和接口返回中默认只返回脱敏联系方式，不返回原始手机号。
4. `refresh token` 不进入 MySQL，统一存入 Redis，并支持主动注销。

## 8. AI 辅助审查

### 8.1 第三范式检查

AI 审查结论：

1. `ch_task`、`ch_task_order`、`ch_review` 等核心表基本满足 3NF。
2. `ch_user.credit_score`、`completed_task_count` 等字段属于**受控反规范化**，本质上是为了提高查询效率而保留的汇总值。

人工判断：

1. 这些汇总字段虽然不是最严格的 3NF 形式，但对于课程项目和个人主页展示非常实用。
2. 后续可以通过定时重算或事件触发更新保证一致性。

### 8.2 索引合理性检查

AI 初稿问题：

1. 只给出了主键，没有针对任务列表和通知列表的组合索引。
2. 未考虑“按任务和状态查当前订单”的高频路径。

人工修正：

1. 补充任务列表、订单有效性、通知中心等关键组合索引。
2. 保留最小必要索引，避免课程项目过早过度优化。

### 8.3 潜在性能瓶颈

1. `keyword` 搜索目前仍可能依赖 `title/description` 的模糊查询，数据量大时会退化。
2. 通知表和状态日志表增长较快，后续可考虑归档或分页优化。
3. 信用统计若每次都实时扫描 `ch_review`，会较慢，因此采用汇总字段缓存。

## 9. 当前设计结论

1. 首版数据库设计以“主链闭环可落地”为第一优先级。
2. 严格的完全规范化不是唯一目标，适度反规范化在个人主页和信用展示场景下是合理的工程权衡。
3. 与认证相关的长时 token 放 Redis，不落主库，是本阶段最重要的安全与一致性边界之一。

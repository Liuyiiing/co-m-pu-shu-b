# CampusHub P4 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 打通 CampusHub P4 可演示版本：P0 用户、任务、订单主链全部可用，P1 评价、信用、通知基本可用，并补齐测试、CI、P4 交付文档。

**Architecture:** 继续采用 P2/P3 定下的分层单体架构。后端以 Spring Boot + MyBatis + MySQL/H2 为主，Controller 只做协议适配，Service 负责事务、权限、状态流转和通知触发，Mapper XML 负责 SQL。前端以 React + Vite + TypeScript 构建实际工作台式应用，用一个统一 API client、轻量路由和集中 session 管理串起核心演示流程。

**Tech Stack:** Java 21 runtime, Spring Boot 4.0.6, MyBatis 4.0.1, MySQL 8, H2 test profile, Maven, React 19, TypeScript 6, Vite 8, GitLab CI, Vitest/React Testing Library.

---

## Baseline

- Current branch: `P4`, tracking `origin/P4`.
- `P4` already contains all `main/P0/P1/P2/P3` README and `docs/**` files; no branch merge is needed.
- Backend smoke test: `mvn -q test` passes after dependencies are available.
- Frontend smoke build: `npm ci && npm run build` passes.
- Backend code is mostly a skeleton: Controller, DTO, VO, domain, mapper interfaces and design-pattern classes exist, while Service and Mapper persistence are mostly placeholders.
- Frontend code is still the Vite template in `frontend/src/App.tsx`.

## Source References

- P4 requirements: `D:/Downloads/P4-编码开发.md`
- Requirements: `docs/P1/04-需求规格说明书.md`, `docs/P1/09-MVP功能范围说明.md`
- Architecture: `docs/P2/03-体系结构设计文档.md`, `docs/P2/ADR/*.md`
- Detailed design: `docs/P3/03-API规范文档.md`, `docs/P3/04-ER图与建表SQL.md`, `docs/P3/05-详细设计文档.md`

## Technical Decisions

1. **Persistence first.** Mapper interfaces already exist, so implementation should add MyBatis XML files under `backend/src/main/resources/mapper/` rather than rewriting to JPA. This keeps the code aligned with P3 and makes SQL visible for review.
2. **Bearer token contract wins.** P3 says clients send `Authorization: Bearer <access_token>`. Replace the current `X-User-Id` / `X-User-Role` trust-header resolver with signed access token parsing. Keep `TokenStore` abstraction so Redis can be swapped in later; for P4 local demo, a thread-safe in-memory refresh-token store is acceptable if documented clearly.
3. **Order is the workflow center after accept.** Keep `POST /api/tasks/{taskId}/accept`, then use order-based paths for completion and confirmation: `POST /api/orders/{orderId}/completion`, `POST /api/orders/{orderId}/confirmation`, `GET /api/orders/{orderId}`.
4. **Notifications are synchronous.** P4 does not need a message queue. Write notification rows inside the same Service transaction where the business event happens.
5. **Frontend is a product app, not a landing page.** First screen should be the task marketplace/workbench with auth-aware navigation, not a marketing hero. Use dense but readable operational UI.
6. **Testing targets the business rules.** Unit tests cover state transitions, validation, token parsing, credit calculation and duplicate-review checks. Integration tests cover one full happy path and at least two failure paths.

## File Structure Map

Backend files to create:

- `backend/src/main/resources/schema.sql`
- `backend/src/main/resources/mapper/UserMapper.xml`
- `backend/src/main/resources/mapper/TaskMapper.xml`
- `backend/src/main/resources/mapper/OrderMapper.xml`
- `backend/src/main/resources/mapper/StatusLogMapper.xml`
- `backend/src/main/resources/mapper/CompletionProofMapper.xml`
- `backend/src/main/resources/mapper/ReviewMapper.xml`
- `backend/src/main/resources/mapper/NotificationMapper.xml`
- `backend/src/main/resources/mapper/ReportMapper.xml`
- `backend/src/main/java/com/campushub/backend/security/PasswordHasher.java`
- `backend/src/main/java/com/campushub/backend/security/TokenService.java`
- `backend/src/test/java/com/campushub/backend/service/AuthServiceImplTest.java`
- `backend/src/test/java/com/campushub/backend/service/TaskServiceImplTest.java`
- `backend/src/test/java/com/campushub/backend/service/OrderServiceImplTest.java`
- `backend/src/test/java/com/campushub/backend/service/ReviewServiceImplTest.java`
- `backend/src/test/java/com/campushub/backend/integration/CampusHubFlowIntegrationTest.java`

Backend files to modify:

- `backend/pom.xml`
- `backend/src/main/resources/application.yaml`
- `backend/src/test/resources/application.yaml`
- `backend/src/main/java/com/campushub/backend/security/CurrentUserArgumentResolver.java`
- `backend/src/main/java/com/campushub/backend/security/RedisTokenStore.java`
- `backend/src/main/java/com/campushub/backend/service/impl/AuthServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/service/impl/TaskServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/service/impl/OrderServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/service/impl/ReviewServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/service/impl/CreditServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/service/impl/NotificationServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/service/impl/ReportServiceImpl.java`
- `backend/src/main/java/com/campushub/backend/common/ErrorCode.java`
- `backend/src/main/java/com/campushub/backend/config/WebConfig.java`

Frontend files to create:

- `frontend/src/api/client.ts`
- `frontend/src/api/types.ts`
- `frontend/src/api/auth.ts`
- `frontend/src/api/tasks.ts`
- `frontend/src/api/orders.ts`
- `frontend/src/api/reviews.ts`
- `frontend/src/api/notifications.ts`
- `frontend/src/state/session.ts`
- `frontend/src/components/AppShell.tsx`
- `frontend/src/components/StatusBadge.tsx`
- `frontend/src/components/LoadingView.tsx`
- `frontend/src/components/EmptyState.tsx`
- `frontend/src/pages/AuthPage.tsx`
- `frontend/src/pages/TaskListPage.tsx`
- `frontend/src/pages/TaskDetailPage.tsx`
- `frontend/src/pages/CreateTaskPage.tsx`
- `frontend/src/pages/OrderDetailPage.tsx`
- `frontend/src/pages/ProfilePage.tsx`
- `frontend/src/pages/NotificationsPage.tsx`
- `frontend/src/test/setup.ts`
- `frontend/src/pages/AuthPage.test.tsx`
- `frontend/src/pages/TaskListPage.test.tsx`

Frontend files to modify:

- `frontend/package.json`
- `frontend/vite.config.ts`
- `frontend/src/App.tsx`
- `frontend/src/App.css`
- `frontend/src/index.css`

Documentation files to create:

- `docs/P4/01-Sprint合并任务看板.md`
- `docs/P4/02-AI代码信任度实验.md`
- `docs/P4/03-AI调试对决.md`
- `docs/P4/04-Bug修复日志.md`
- `docs/P4/05-演示说明.md`
- `docs/P4/06-AI协作反思日志-Phase4.md`

Documentation files to modify:

- `README.md`
- `backend/README.md`
- `frontend/README.md`

---

### Task 1: Backend Persistence Baseline

**Files:**
- Create: `backend/src/main/resources/schema.sql`
- Create: `backend/src/main/resources/mapper/UserMapper.xml`
- Create: `backend/src/main/resources/mapper/TaskMapper.xml`
- Create: `backend/src/main/resources/mapper/OrderMapper.xml`
- Create: `backend/src/main/resources/mapper/StatusLogMapper.xml`
- Create: `backend/src/main/resources/mapper/CompletionProofMapper.xml`
- Create: `backend/src/main/resources/mapper/ReviewMapper.xml`
- Create: `backend/src/main/resources/mapper/NotificationMapper.xml`
- Create: `backend/src/main/resources/mapper/ReportMapper.xml`
- Modify: `backend/src/main/resources/application.yaml`
- Modify: `backend/src/test/resources/application.yaml`
- Test: `backend/src/test/java/com/campushub/backend/mapper/PersistenceSmokeTest.java`

- [ ] **Step 1: Write failing mapper smoke test**

Create `backend/src/test/java/com/campushub/backend/mapper/PersistenceSmokeTest.java`:

```java
package com.campushub.backend.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.campushub.backend.common.enums.Role;
import com.campushub.backend.common.enums.UserStatus;
import com.campushub.backend.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PersistenceSmokeTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void insertsAndFindsUserByStudentNo() {
        User user = User.builder()
                .studentNo("20240001")
                .passwordHash("$2a$10$demo")
                .nickname("测试用户")
                .role(Role.USER)
                .campusVerified(false)
                .creditScore(100)
                .completedTaskCount(0)
                .positiveReviewCount(0)
                .negativeReviewCount(0)
                .status(UserStatus.ACTIVE)
                .deleted(false)
                .build();

        int inserted = userRepository.insert(user);

        assertThat(inserted).isEqualTo(1);
        assertThat(user.getId()).isNotNull();
        assertThat(userRepository.findByStudentNo("20240001").getNickname()).isEqualTo("测试用户");
    }
}
```

- [ ] **Step 2: Run test to verify current mapper gap**

Run:

```bash
cd backend
mvn -q -Dtest=PersistenceSmokeTest test
```

Expected: FAIL with a MyBatis mapped statement or missing table error before XML and schema are added.

- [ ] **Step 3: Add schema and mapper location config**

Modify `backend/src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: backend
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/campushub
    username: root
    password: 123456
  sql:
    init:
      mode: never

mybatis:
  mapper-locations: classpath*:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
```

Modify `backend/src/test/resources/application.yaml`:

```yaml
spring:
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:campushub;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false
    username: sa
    password:
  sql:
    init:
      mode: always

mybatis:
  mapper-locations: classpath*:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
```

- [ ] **Step 4: Implement SQL schema from P3 ER**

Create `backend/src/main/resources/schema.sql` using the eight tables from `docs/P3/04-ER图与建表SQL.md`: `ch_user`, `ch_task`, `ch_task_order`, `ch_task_status_log`, `ch_completion_proof`, `ch_review`, `ch_notification`, `ch_report`.

For H2 compatibility, use `AUTO_INCREMENT`, `DATETIME`, `DECIMAL(10,2)`, `TINYINT`, `VARCHAR`, and keep foreign keys. Do not include MySQL-only `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4` in this file.

- [ ] **Step 5: Implement MyBatis XML for existing mapper interfaces**

Example pattern for `backend/src/main/resources/mapper/UserMapper.xml`:

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.campushub.backend.mapper.UserRepository">
  <resultMap id="UserResultMap" type="com.campushub.backend.domain.User">
    <id property="id" column="id"/>
    <result property="studentNo" column="student_no"/>
    <result property="passwordHash" column="password_hash"/>
    <result property="nickname" column="nickname"/>
    <result property="college" column="college"/>
    <result property="phoneMasked" column="phone_masked"/>
    <result property="email" column="email"/>
    <result property="role" column="role"/>
    <result property="campusVerified" column="campus_verified"/>
    <result property="creditScore" column="credit_score"/>
    <result property="completedTaskCount" column="completed_task_count"/>
    <result property="positiveReviewCount" column="positive_review_count"/>
    <result property="negativeReviewCount" column="negative_review_count"/>
    <result property="status" column="status"/>
    <result property="createdAt" column="created_at"/>
    <result property="updatedAt" column="updated_at"/>
    <result property="deleted" column="is_deleted"/>
  </resultMap>

  <select id="findById" resultMap="UserResultMap">
    SELECT * FROM ch_user WHERE id = #{id} AND is_deleted = 0
  </select>

  <select id="findByStudentNo" resultMap="UserResultMap">
    SELECT * FROM ch_user WHERE student_no = #{studentNo} AND is_deleted = 0
  </select>

  <insert id="insert" parameterType="com.campushub.backend.domain.User" useGeneratedKeys="true" keyProperty="id">
    INSERT INTO ch_user (
      student_no, password_hash, nickname, college, phone_masked, email, role,
      campus_verified, credit_score, completed_task_count, positive_review_count,
      negative_review_count, status, is_deleted
    ) VALUES (
      #{studentNo}, #{passwordHash}, #{nickname}, #{college}, #{phoneMasked}, #{email}, #{role},
      #{campusVerified}, #{creditScore}, #{completedTaskCount}, #{positiveReviewCount},
      #{negativeReviewCount}, #{status}, #{deleted}
    )
  </insert>

  <update id="update" parameterType="com.campushub.backend.domain.User">
    UPDATE ch_user
    SET nickname = #{nickname},
        college = #{college},
        phone_masked = #{phoneMasked},
        email = #{email},
        credit_score = #{creditScore},
        completed_task_count = #{completedTaskCount},
        positive_review_count = #{positiveReviewCount},
        negative_review_count = #{negativeReviewCount},
        status = #{status}
    WHERE id = #{id} AND is_deleted = 0
  </update>
</mapper>
```

Use the same namespace pattern for the other mapper XML files. Each method already declared in `backend/src/main/java/com/campushub/backend/mapper/*.java` must have a matching XML statement.

- [ ] **Step 6: Run tests**

Run:

```bash
cd backend
mvn -q test
```

Expected: PASS, including `PersistenceSmokeTest`.

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/resources backend/src/test/resources/application.yaml backend/src/test/java/com/campushub/backend/mapper/PersistenceSmokeTest.java
git commit -m "feat: add persistence schema and mybatis mappings"
```

---

### Task 2: Backend Authentication and Bearer Token

**Files:**
- Modify: `backend/pom.xml`
- Create: `backend/src/main/java/com/campushub/backend/security/PasswordHasher.java`
- Create: `backend/src/main/java/com/campushub/backend/security/TokenService.java`
- Modify: `backend/src/main/java/com/campushub/backend/security/CurrentUserArgumentResolver.java`
- Modify: `backend/src/main/java/com/campushub/backend/security/RedisTokenStore.java`
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/AuthServiceImpl.java`
- Modify: `backend/src/main/java/com/campushub/backend/common/ErrorCode.java`
- Test: `backend/src/test/java/com/campushub/backend/service/AuthServiceImplTest.java`

- [ ] **Step 1: Write auth service tests**

Create tests for:

- duplicate student number returns `DUPLICATE_STUDENT_NO`
- register stores a BCrypt hash, not raw password
- login returns non-empty access and refresh tokens
- invalid password throws `UNAUTHORIZED`
- refresh token rotation returns a new access token
- logout invalidates refresh token

Run:

```bash
cd backend
mvn -q -Dtest=AuthServiceImplTest test
```

Expected: FAIL because current implementation returns hard-coded placeholder access tokens and does not persist users.

- [ ] **Step 2: Add password hashing dependency**

Modify `backend/pom.xml`:

```xml
<dependency>
  <groupId>org.springframework.security</groupId>
  <artifactId>spring-security-crypto</artifactId>
</dependency>
```

- [ ] **Step 3: Implement password hashing**

Create `backend/src/main/java/com/campushub/backend/security/PasswordHasher.java`:

```java
package com.campushub.backend.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String hash(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String passwordHash) {
        return encoder.matches(rawPassword, passwordHash);
    }
}
```

- [ ] **Step 4: Implement signed access tokens**

Create `TokenService` using JDK `javax.crypto.Mac` with HMAC-SHA256. Token payload must include `userId`, `role`, and `expiresAtEpochSecond`. Verification must reject malformed, expired, or tampered tokens with `UNAUTHORIZED`.

- [ ] **Step 5: Replace header trust resolver**

Modify `CurrentUserArgumentResolver` so it reads:

```http
Authorization: Bearer <access_token>
```

It should parse and verify the token through `TokenService`, then return `AuthenticatedUser`.

- [ ] **Step 6: Implement real AuthService**

Rules:

- `register`: reject duplicate `studentNo`; hash password; set defaults `Role.USER`, `campusVerified=false`, `creditScore=100`, counts `0`, `UserStatus.ACTIVE`, `deleted=false`; insert user; return generated ID.
- `login`: find user by `studentNo`; verify password; sign access token; create random refresh token; save it through `TokenStore`.
- `refresh`: validate refresh token; sign a new access token.
- `logout`: delete refresh token from `TokenStore`.
- `getCurrentUser`: load user and return profile fields.

- [ ] **Step 7: Run auth and full backend tests**

```bash
cd backend
mvn -q -Dtest=AuthServiceImplTest test
mvn -q test
```

Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add backend/pom.xml backend/src/main/java/com/campushub/backend/security backend/src/main/java/com/campushub/backend/service/impl/AuthServiceImpl.java backend/src/main/java/com/campushub/backend/common/ErrorCode.java backend/src/test/java/com/campushub/backend/service/AuthServiceImplTest.java
git commit -m "feat: implement bearer token authentication"
```

---

### Task 3: Backend Task Publishing, Listing, and Detail

**Files:**
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/TaskServiceImpl.java`
- Modify: `backend/src/main/resources/mapper/TaskMapper.xml`
- Modify: `backend/src/main/resources/mapper/UserMapper.xml`
- Test: `backend/src/test/java/com/campushub/backend/service/TaskServiceImplTest.java`

- [ ] **Step 1: Write task service tests**

Cover:

- authenticated user can publish a task and receives generated `taskId`
- reward cannot be negative through DTO validation
- list filters by `category`, `businessStatus`, `keyword`
- detail contains requester nickname and status
- nonexistent task throws `RESOURCE_NOT_FOUND`

Run:

```bash
cd backend
mvn -q -Dtest=TaskServiceImplTest test
```

Expected: FAIL because current task service returns empty or null-filled responses.

- [ ] **Step 2: Implement `createTask`**

Implementation rules:

- load requester by ID; if missing, throw `UNAUTHORIZED`
- build `Task` from `CreateTaskRequest`
- call `task.publish()`
- insert through `TaskRepository`
- return `CreateTaskResponse(task.getId(), TaskStatus.OPEN)`

- [ ] **Step 3: Implement paginated list**

Mapper query rules:

- default `pageNum=1`, `pageSize=10`
- filter only non-deleted tasks
- default list should show `business_status='OPEN'` unless query explicitly asks another status
- keyword uses `title LIKE` or `description LIKE`
- sort by `created_at DESC`

- [ ] **Step 4: Implement detail**

Detail must include:

- task fields
- requester ID and nickname
- status
- view count increment can be deferred until after the MVP path is stable

- [ ] **Step 5: Run tests**

```bash
cd backend
mvn -q -Dtest=TaskServiceImplTest test
mvn -q test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/com/campushub/backend/service/impl/TaskServiceImpl.java backend/src/main/resources/mapper/TaskMapper.xml backend/src/test/java/com/campushub/backend/service/TaskServiceImplTest.java
git commit -m "feat: implement task publishing and browsing"
```

---

### Task 4: Backend Order Workflow and State Logs

**Files:**
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/OrderServiceImpl.java`
- Modify: `backend/src/main/resources/mapper/OrderMapper.xml`
- Modify: `backend/src/main/resources/mapper/TaskMapper.xml`
- Modify: `backend/src/main/resources/mapper/StatusLogMapper.xml`
- Modify: `backend/src/main/resources/mapper/CompletionProofMapper.xml`
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/NotificationServiceImpl.java`
- Test: `backend/src/test/java/com/campushub/backend/service/OrderServiceImplTest.java`

- [ ] **Step 1: Write order workflow tests**

Cover:

- provider accepts an `OPEN` task
- requester cannot accept own task
- second provider cannot accept an already accepted task
- provider can submit completion proof
- requester can confirm completion
- unrelated user cannot view order detail
- provider cannot confirm requester-only completion

Run:

```bash
cd backend
mvn -q -Dtest=OrderServiceImplTest test
```

Expected: FAIL because current service does not load or update persistence.

- [ ] **Step 2: Implement accept transaction**

Transaction sequence:

1. `TaskRepository.lockAndFindById(taskId)`
2. reject missing task with `RESOURCE_NOT_FOUND`
3. reject `requesterId == providerId` with `FORBIDDEN`
4. reject status not `OPEN` with `TASK_NOT_OPEN`
5. reject existing active order with `ORDER_STATE_CONFLICT`
6. create `TaskOrder`
7. update task status to `IN_PROGRESS`
8. insert `TaskStatusLog` with `ActionType.ACCEPT`
9. create notification for requester

- [ ] **Step 3: Implement submit completion**

Rules:

- only provider can submit
- current order must be `ACCEPTED`
- current task must be `IN_PROGRESS`
- insert completion proofs
- update order to `PENDING_CONFIRM`
- update task to `PENDING_CONFIRM`
- insert status log with `SUBMIT_COMPLETION`
- notify requester

- [ ] **Step 4: Implement confirm completion**

Rules:

- only requester can confirm
- if `approved=true`: task and order become `COMPLETED`
- if `approved=false`: task and order become `DISPUTED`
- insert status log with `CONFIRM_COMPLETION` or `RAISE_DISPUTE`
- notify provider

- [ ] **Step 5: Implement order detail**

Detail includes:

- order ID, task ID, requester ID, provider ID
- order status and task status
- completion proofs
- status logs in chronological order

- [ ] **Step 6: Run tests**

```bash
cd backend
mvn -q -Dtest=OrderServiceImplTest test
mvn -q test
```

Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/java/com/campushub/backend/service/impl/OrderServiceImpl.java backend/src/main/resources/mapper/OrderMapper.xml backend/src/main/resources/mapper/TaskMapper.xml backend/src/main/resources/mapper/StatusLogMapper.xml backend/src/main/resources/mapper/CompletionProofMapper.xml backend/src/test/java/com/campushub/backend/service/OrderServiceImplTest.java
git commit -m "feat: implement order state workflow"
```

---

### Task 5: Backend Reviews, Credit, Notifications, and Reports

**Files:**
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/ReviewServiceImpl.java`
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/CreditServiceImpl.java`
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/NotificationServiceImpl.java`
- Modify: `backend/src/main/java/com/campushub/backend/service/impl/ReportServiceImpl.java`
- Modify: `backend/src/main/resources/mapper/ReviewMapper.xml`
- Modify: `backend/src/main/resources/mapper/NotificationMapper.xml`
- Modify: `backend/src/main/resources/mapper/ReportMapper.xml`
- Modify: `backend/src/main/resources/mapper/UserMapper.xml`
- Test: `backend/src/test/java/com/campushub/backend/service/ReviewServiceImplTest.java`

- [ ] **Step 1: Write tests for P1 modules**

Cover:

- completed order allows requester and provider to review each other
- same reviewer cannot review same order twice
- order not completed rejects review
- credit score changes by rating: `5 -> +2`, `4 -> +1`, `3 -> 0`, `2 -> -1`, `1 -> -2`
- notification list returns generated events
- mark notification read updates `is_read`
- non-admin cannot handle reports

Run:

```bash
cd backend
mvn -q -Dtest=ReviewServiceImplTest test
```

Expected: FAIL because current modules are placeholders.

- [ ] **Step 2: Implement review and credit**

Rules:

- order must be `COMPLETED`
- reviewer must be requester or provider
- reviewee must be the other party
- rely on unique key `uk_review_order_reviewer`
- update user aggregate fields in `CreditServiceImpl`
- create notification for reviewee

- [ ] **Step 3: Implement notification persistence**

Rules:

- `NotificationFactory` builds title/content
- `NotificationServiceImpl.createNotification` inserts a row
- `listNotifications(userId)` returns newest first
- `markAsRead(notificationId, userId)` only updates receiver's notification

- [ ] **Step 4: Implement report basics**

Rules:

- create report for `TASK`, `REVIEW`, or `USER`
- handler must be `Role.ADMIN`
- handling report updates status, handler, result and handled time
- P4 UI may expose report creation; admin handling can stay API-first if time is tight

- [ ] **Step 5: Run tests**

```bash
cd backend
mvn -q -Dtest=ReviewServiceImplTest test
mvn -q test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/com/campushub/backend/service/impl backend/src/main/resources/mapper backend/src/test/java/com/campushub/backend/service/ReviewServiceImplTest.java
git commit -m "feat: implement review credit notification basics"
```

---

### Task 6: Frontend Foundation

**Files:**
- Modify: `frontend/package.json`
- Modify: `frontend/vite.config.ts`
- Create: `frontend/src/api/client.ts`
- Create: `frontend/src/api/types.ts`
- Create: `frontend/src/state/session.ts`
- Create: `frontend/src/components/AppShell.tsx`
- Create: `frontend/src/components/StatusBadge.tsx`
- Create: `frontend/src/components/LoadingView.tsx`
- Create: `frontend/src/components/EmptyState.tsx`
- Modify: `frontend/src/App.tsx`
- Modify: `frontend/src/App.css`
- Modify: `frontend/src/index.css`

- [ ] **Step 1: Add frontend test and routing dependencies**

Run:

```bash
cd frontend
npm install react-router-dom
npm install -D vitest jsdom @testing-library/react @testing-library/jest-dom @testing-library/user-event
```

Expected: `package.json` and `package-lock.json` update.

- [ ] **Step 2: Add scripts**

Modify `frontend/package.json`:

```json
{
  "scripts": {
    "dev": "vite",
    "build": "tsc -b && vite build",
    "lint": "eslint .",
    "preview": "vite preview",
    "test": "vitest run",
    "test:watch": "vitest"
  }
}
```

- [ ] **Step 3: Configure dev proxy and tests**

Modify `frontend/vite.config.ts`:

```ts
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
  },
})
```

- [ ] **Step 4: Implement API client**

Create `frontend/src/api/types.ts`:

```ts
export type ApiResponse<T> = {
  code: string
  message: string
  data: T
  requestId: string
}

export type PageResponse<T> = {
  total: number
  pageNum: number
  pageSize: number
  records: T[]
}
```

Create `frontend/src/api/client.ts`:

```ts
import type { ApiResponse } from './types'
import { getAccessToken, clearSession } from '../state/session'

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  headers.set('Content-Type', 'application/json')

  const token = getAccessToken()
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(path, { ...init, headers })
  const body = (await response.json()) as ApiResponse<T>

  if (!response.ok || body.code !== 'SUCCESS') {
    if (response.status === 401) {
      clearSession()
    }
    throw new Error(body.message || '请求失败')
  }

  return body.data
}
```

- [ ] **Step 5: Implement session storage**

Create `frontend/src/state/session.ts` with `saveSession`, `clearSession`, `getAccessToken`, `getCurrentUserId`, and `getSessionSnapshot`. Store `accessToken`, `refreshToken`, `userId`, and `role` in `localStorage`.

- [ ] **Step 6: Replace Vite template with app shell**

`App.tsx` should route between:

- `/login`
- `/tasks`
- `/tasks/new`
- `/tasks/:taskId`
- `/orders/:orderId`
- `/profile`
- `/notifications`

Default route redirects to `/tasks`.

- [ ] **Step 7: Run frontend checks**

```bash
cd frontend
npm run lint
npm run test
npm run build
```

Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add frontend/package.json frontend/package-lock.json frontend/vite.config.ts frontend/src
git commit -m "feat: add frontend app foundation"
```

---

### Task 7: Frontend P0 Core Flow

**Files:**
- Create: `frontend/src/api/auth.ts`
- Create: `frontend/src/api/tasks.ts`
- Create: `frontend/src/api/orders.ts`
- Create: `frontend/src/pages/AuthPage.tsx`
- Create: `frontend/src/pages/TaskListPage.tsx`
- Create: `frontend/src/pages/CreateTaskPage.tsx`
- Create: `frontend/src/pages/TaskDetailPage.tsx`
- Create: `frontend/src/pages/OrderDetailPage.tsx`
- Test: `frontend/src/pages/AuthPage.test.tsx`
- Test: `frontend/src/pages/TaskListPage.test.tsx`

- [ ] **Step 1: Write frontend tests for auth and list**

Tests should assert:

- login form calls `/api/auth/login`
- successful login saves session and navigates to `/tasks`
- task list renders returned task titles
- task list shows empty state when records are empty

Run:

```bash
cd frontend
npm run test
```

Expected: FAIL before pages exist.

- [ ] **Step 2: Implement auth API and page**

`AuthPage` must provide login and register tabs. Login submits `studentNo/password`; register submits `studentNo/password/nickname/college/phone`. Show backend error messages inline.

- [ ] **Step 3: Implement task list**

`TaskListPage` must show:

- keyword input
- category select
- status select
- task table/list with title, category, reward, status, requester nickname
- create task button
- detail link

- [ ] **Step 4: Implement create task page**

Fields:

- title
- description
- category
- location
- expectedTime
- reward

Client validation mirrors P3: title required, description required, category required, reward non-negative.

- [ ] **Step 5: Implement task detail and accept**

`TaskDetailPage` must:

- fetch `GET /api/tasks/{taskId}`
- show complete task data
- show accept button when status is `OPEN`
- call `POST /api/tasks/{taskId}/accept`
- navigate to `/orders/{orderId}` on success

- [ ] **Step 6: Implement order detail actions**

`OrderDetailPage` must:

- show order status, task status, proofs, logs
- allow provider to submit text proof
- allow requester to confirm or raise dispute
- disable impossible actions based on status

- [ ] **Step 7: Run checks**

```bash
cd frontend
npm run lint
npm run test
npm run build
```

Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add frontend/src
git commit -m "feat: implement frontend core task flow"
```

---

### Task 8: Frontend P1 Review, Credit, Notifications, and Report Entry

**Files:**
- Create: `frontend/src/api/reviews.ts`
- Create: `frontend/src/api/notifications.ts`
- Create: `frontend/src/pages/ProfilePage.tsx`
- Create: `frontend/src/pages/NotificationsPage.tsx`
- Modify: `frontend/src/pages/OrderDetailPage.tsx`
- Modify: `frontend/src/pages/TaskDetailPage.tsx`

- [ ] **Step 1: Add review form to completed orders**

`OrderDetailPage` must show review form only when order status is `COMPLETED`. Fields: rating `1-5`, reviewee selection inferred from order participants, content.

- [ ] **Step 2: Add profile page**

`ProfilePage` must show:

- current user nickname/studentNo/role
- credit score
- completed task count
- review counts
- recent reviews if endpoint data is available

- [ ] **Step 3: Add notifications page**

`NotificationsPage` must:

- list notification title/content/time/read state
- call mark-as-read endpoint
- update UI immediately after success

- [ ] **Step 4: Add report entry**

Add a compact report action on task detail and review items. It posts `targetType`, `targetId`, `reasonType`, `reasonDetail`. Keep admin handling API-first for P4 unless time remains.

- [ ] **Step 5: Run checks**

```bash
cd frontend
npm run lint
npm run test
npm run build
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add frontend/src
git commit -m "feat: add review notification and report UI"
```

---

### Task 9: Full-Flow Integration Tests and CI Hardening

**Files:**
- Create: `backend/src/test/java/com/campushub/backend/integration/CampusHubFlowIntegrationTest.java`
- Modify: `.gitlab/backend.yml`
- Modify: `.gitlab/frontend.yml`
- Modify: `frontend/package.json`

- [ ] **Step 1: Write backend full-flow integration test**

`CampusHubFlowIntegrationTest` should use `MockMvc` to execute:

1. register requester
2. register provider
3. requester login
4. provider login
5. requester creates task
6. provider lists tasks
7. provider accepts task
8. provider submits completion
9. requester confirms completion
10. both sides submit reviews
11. requester lists notifications

Use `Authorization: Bearer <token>` for authenticated requests.

- [ ] **Step 2: Write two exception-flow tests**

Test A: unauthenticated `POST /api/tasks` returns `401`.

Test B: duplicate accept returns `409` with `ORDER_STATE_CONFLICT` or `TASK_NOT_OPEN`.

- [ ] **Step 3: Add coverage support**

Add JaCoCo to `backend/pom.xml` and configure a report target. Do not fail the build at exactly 60% until the test suite is stable; first publish the report and record coverage in `docs/P4/05-演示说明.md`.

- [ ] **Step 4: Make frontend test non-empty**

Because `frontend-test` currently uses `npm test --if-present`, after Task 6 it must run real Vitest tests:

```yaml
script:
  - cd frontend
  - if [ -f package-lock.json ]; then npm ci; else npm install; fi
  - npm run test
```

- [ ] **Step 5: Run local verification**

```bash
cd backend
mvn -q test
cd ../frontend
npm run lint
npm run test
npm run build
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add backend/pom.xml backend/src/test .gitlab/backend.yml .gitlab/frontend.yml frontend/package.json frontend/src
git commit -m "test: cover core flow and strengthen ci"
```

---

### Task 10: P4 Documentation and Demo Readiness

**Files:**
- Create: `docs/P4/01-Sprint合并任务看板.md`
- Create: `docs/P4/02-AI代码信任度实验.md`
- Create: `docs/P4/03-AI调试对决.md`
- Create: `docs/P4/04-Bug修复日志.md`
- Create: `docs/P4/05-演示说明.md`
- Create: `docs/P4/06-AI协作反思日志-Phase4.md`
- Modify: `README.md`
- Modify: `backend/README.md`
- Modify: `frontend/README.md`

- [ ] **Step 1: Create Sprint board**

Create `docs/P4/01-Sprint合并任务看板.md` with columns:

```markdown
| 优先级 | 模块 | 任务 | 负责人 | 状态 | 完成标准 |
| --- | --- | --- | --- | --- | --- |
| P0 | 用户管理 | 注册、登录、Bearer token、当前用户 |  | Done | 用户可登录并调用受保护接口 |
| P0 | 任务 | 发布、列表、筛选、详情 |  | Done | 任务大厅可浏览并进入详情 |
| P0 | 订单 | 接单、提交完成、确认完成、状态日志 |  | Done | 主链可演示 |
| P1 | 评价信用 | 双向评价、防重复、信用更新 |  | Done | 完成订单后双方可评价 |
| P1 | 通知 | 关键节点通知、列表、已读 |  | Done | 用户可看到状态提醒 |
| 测试 | 质量保障 | 单测、集成测试、CI |  | Done | 本地和 CI 测试通过 |
```

- [ ] **Step 2: Record AI code trust experiment**

Use login validation or order status update as the experiment. Include prompt, raw AI summary, compile/test result before manual fix, manual findings, fixes and retest result.

- [ ] **Step 3: Record AI debugging duel**

Use two real bugs encountered during implementation. Good candidates:

- Bearer token resolver mismatch with old `X-User-Id` headers
- MyBatis XML mapped statement or H2 schema mismatch
- duplicate accept race/business conflict

- [ ] **Step 4: Create demo guide**

`docs/P4/05-演示说明.md` must include:

- backend start command
- frontend start command
- database initialization command
- demo accounts
- main demo path
- known simplifications
- latest local verification commands and results

- [ ] **Step 5: Update READMEs**

Root README must no longer say the repo is only P0/P1. It should describe current P4 state, tech stack, how to run backend/frontend/tests, and where P4 docs live.

- [ ] **Step 6: Run final verification**

```bash
git status --short --branch
cd backend
mvn -q test
cd ../frontend
npm run lint
npm run test
npm run build
```

Expected: branch is `P4`, tests and builds pass, only intended files changed.

- [ ] **Step 7: Commit**

```bash
git add README.md backend/README.md frontend/README.md docs/P4
git commit -m "docs: add p4 delivery materials"
```

---

## Execution Strategy

Use `superpowers:subagent-driven-development` for implementation. Recommended split:

1. Backend persistence worker owns Task 1.
2. Backend auth worker owns Task 2.
3. Backend business-flow worker owns Tasks 3 and 4 after Task 1 and Task 2 pass.
4. Backend P1 worker owns Task 5 after Task 4 pass.
5. Frontend worker owns Tasks 6, 7, and 8 after backend API paths are stable.
6. Verification worker owns Task 9 after backend and frontend main flow exist.
7. Documentation worker owns Task 10, but must use real implementation/test results.

Do not run multiple implementation workers that edit the same module at the same time. Parallel work is safe only when write sets are disjoint, such as backend persistence and frontend foundation.

## Self-Review

- Spec coverage: P0 user/task/order main chain is covered by Tasks 1-4 and 7. P1 review/credit/notification/report entry is covered by Tasks 5 and 8. Testing, CI, P4 reports and demo docs are covered by Tasks 9-10.
- Placeholder scan: no task uses undefined file paths; each task includes concrete files, commands and expected outcomes.
- Type consistency: API terms align with current backend names: `ApiResponse<T>`, `PageResponse<T>`, `TaskStatus`, `OrderStatus`, `Authorization: Bearer`.
- Known scope control: payment, complex recommendation, full chat and data dashboard are intentionally excluded from P4 implementation.

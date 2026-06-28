# CampusHub Backend

后端是 CampusHub P4 主链的 Spring Boot 服务，负责用户认证、任务、订单、评价信用、通知和举报等 API。P4 演示以本地测试和 GitLab CI 结果为准。

## 技术栈

| 项目 | 说明 |
| --- | --- |
| 运行时 | Java / JDK 21 |
| 框架 | Spring Boot 4 |
| 持久化 | MyBatis |
| 数据库 | MySQL 8，本地测试使用 H2 |
| 构建 | Maven |
| 测试 | JUnit, Spring Boot Test |
| 覆盖率 | JaCoCo，由 GitLab CI 生成报告 |

## 配置

默认本地数据库配置位于 `src/main/resources/application.yaml`：

```text
jdbc:mysql://localhost:3306/campushub
username: root
password: 123456
```

测试配置位于 `src/test/resources/application.yaml`，使用 H2 内存库。

## 数据库初始化

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS campushub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p campushub < src/main/resources/schema.sql
```

## 启动

```bash
mvn spring-boot:run
```

默认地址：

```text
http://localhost:8080
```

## 测试与构建

```bash
mvn -q test
mvn -q package
```

CI 中后端测试使用以下形式生成覆盖率报告：

```bash
mvn --batch-mode org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report
```

报告位置：

```text
target/surefire-reports/
target/site/jacoco/
```

## P4 API 主链

| 模块 | 关键能力 |
| --- | --- |
| 认证 | 注册、登录、刷新 token、注销、当前用户 |
| 任务 | 发布、列表筛选、详情 |
| 订单 | 接单、提交完成凭证、确认完成、状态日志 |
| 评价信用 | 双向评价、防重复评价、信用分更新 |
| 通知 | 关键业务节点通知、列表、已读 |
| 举报 | 创建举报、管理员处理举报 |

受保护接口统一使用：

```http
Authorization: Bearer <access_token>
```

## 协作边界

Docs/CI Worker 只维护 README、P4 文档和 CI 配置；后端源码改动由后端功能 worker 负责。若本地验证发现鉴权、持久化或订单状态流转问题，以测试失败和 `docs/P4/04-Bug修复日志.md` 的验收记录为准。

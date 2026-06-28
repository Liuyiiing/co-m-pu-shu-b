# CampusHub

CampusHub 是面向大学校园场景的互助服务平台，目标是把散落在微信群、QQ 群、贴吧中的互助需求集中到一个可信、可追踪、可评价的平台中。P4 阶段聚焦可演示主链：用户登录、任务发布与浏览、接单履约、确认完成、双向评价、信用更新、通知查看和举报入口。

## 当前阶段

当前分支为 `P4`，用于软件工程与计算 II 课程 P4 编码开发与演示交付。仓库已经包含 P0 到 P3 的阶段文档，并补齐 P4 文档、演示说明和 CI 质量门禁。最终功能可用性以本地验证命令和 GitLab CI 结果为准。

## 团队成员

| 成员 | 暂定角色 |
| --- | --- |
| 李新昊 | 架构负责人 |
| 刘洋 | 开发负责人 |
| 陆泓 | 需求负责人 |
| 刘君杰 | 测试负责人 |

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4, Java, MyBatis, Maven |
| 数据库 | MySQL 8，本地测试使用 H2 |
| 前端 | React, TypeScript, Vite |
| 测试 | JUnit, Spring Boot Test, Vitest / React Testing Library |
| CI | GitLab CI, Maven, Node.js, JaCoCo |

## 目录结构

```text
CampusHub/
├─ backend/                 # Spring Boot 后端
├─ frontend/                # React + Vite 前端
├─ docs/
│  ├─ P0/                   # 项目启动阶段文档
│  ├─ P1/                   # 需求分析阶段文档
│  ├─ P2/                   # 架构设计阶段文档
│  ├─ P3/                   # 详细设计阶段文档
│  └─ P4/                   # 编码开发、演示与 AI 协作材料
├─ .gitlab/                 # GitLab CI 子流水线配置
└─ .gitlab-ci.yml           # GitLab CI 主流水线
```

## 本地运行

### 数据库

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS campushub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p campushub < backend/src/main/resources/schema.sql
```

默认后端配置连接 `jdbc:mysql://localhost:3306/campushub`，账号为 `root`，密码为 `123456`。

### 后端

```bash
cd backend
mvn spring-boot:run
```

### 前端

```bash
cd frontend
npm ci
npm run dev
```

## 本地验证

```bash
git status --short --branch
cd backend
mvn -q test
cd ../frontend
npm run lint
npm run test
npm run build
```

如果前端测试脚本尚未由功能 worker 合入，`npm run test` 会直接暴露该缺口；这是 P4 CI 的预期质量门禁。

## P4 文档索引

| 文档 | 说明 |
| --- | --- |
| `docs/P4/01-Sprint合并任务看板.md` | P4 Sprint 合并任务与完成标准 |
| `docs/P4/02-AI代码信任度实验.md` | 登录鉴权链路的 AI 代码信任度实验 |
| `docs/P4/03-AI调试对决.md` | 鉴权、前端测试和覆盖率问题调试记录 |
| `docs/P4/04-Bug修复日志.md` | P4 集成与文档交付问题记录 |
| `docs/P4/05-演示说明.md` | 数据库、后端、前端与演示路径说明 |
| `docs/P4/06-AI协作反思日志-Phase4.md` | Phase 4 AI 协作反思 |

## CI 说明

主流水线包含文档结构检查，并触发后端与前端子流水线：

1. 后端流水线执行结构检查、Maven validate、测试与打包，并发布 JUnit 与 JaCoCo 报告。
2. 前端流水线执行结构检查、lint、真实测试脚本和生产构建。
3. P4 文档缺失会使 `docs-structure-check` 失败。

## 远程仓库

- GitHub: [CampusHub](https://github.com/xilufeisaigao/CampusHub)

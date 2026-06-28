# Bug 修复日志

## 日志说明

本日志记录 P4 集成与文档交付阶段发现的问题，以及最终合入前的修复状态。涉及后端、前端、CI 和文档的改动均以本地验证命令为准。

| 编号 | 类型 | 现象 | 根因 | 修复措施 | 验证方式 | 状态 |
| --- | --- | --- | --- | --- | --- | --- |
| CI-FE-001 | CI | 前端测试 job 在没有 `test` 脚本时仍可能通过 | 使用 `npm test --if-present` 容忍空测试 | `.gitlab/frontend.yml` 改为 `npm run test`，前端补充 Vitest 测试脚本 | `cd frontend && npm run test`，CI `frontend-test` | Fixed |
| CI-BE-001 | CI | 后端测试缺少 JUnit 与覆盖率产物 | `backend-test` 只运行 Maven test，没有 artifacts | 增加 JaCoCo `prepare-agent` 与 `report`，发布 surefire 和 jacoco 目录 | GitLab artifacts 中检查 `surefire-reports` 与 `target/site/jacoco` | Fixed |
| CI-DOC-001 | CI | 文档结构检查没有覆盖 P4 六份交付材料 | 主流水线仍只检查 P2 关键文档 | `.gitlab-ci.yml` 增加 `docs/P4` 六份文件存在性检查 | CI `docs-structure-check` | Fixed |
| DOC-001 | 文档 | 根 README 仍描述为 P0/P1 阶段 | README 未随 P4 计划更新 | 重写根 README，补充 P4 状态、技术栈、运行测试和文档索引 | 人工阅读与 Markdown 文件存在性检查 | Fixed |
| DOC-002 | 文档 | backend/frontend README 仍是占位或 Vite 模板 | 子项目说明没有承接 P4 交付 | 重写两个子项目 README，说明启动、测试、CI 和当前边界 | 人工阅读与 CI 文档检查 | Fixed |
| AUTH-001 | 后端契约 | 受保护接口可能读取 `X-User-Id` / `X-User-Role` | 鉴权实现与 P3/P4 Bearer token 契约不一致 | `CurrentUserArgumentResolver` 改为解析 `Authorization: Bearer`，注册使用 BCrypt，登录返回签名 token | `mvn -q test` 中未认证访问与完整主链集成测试 | Fixed |
| FLOW-001 | 后端主链 | 订单接单、完成、确认可能返回占位响应 | Service 层存在演示占位实现 | 补齐任务、订单、凭证、状态日志、通知、评价和信用计算的真实持久化流程 | `mvn -q test` 中 `CampusHubFlowIntegrationTest` | Fixed |
| FE-001 | 前端主链 | 前端仍是 Vite 模板，无法演示 P4 流程 | 缺少路由、API client、session 和业务页面 | 补齐登录注册、任务大厅、发布、详情接单、订单处理、评价、通知和个人页 | `npm run lint`、`npm run test`、`npm run build` | Fixed |

## 回归关注

1. CI 从“尽量通过”调整为“缺失质量门禁即失败”，因此前端必须提供真实 `test` 脚本。
2. 后端覆盖率报告先发布不强制阈值，避免测试体系尚未稳定时产生噪声；演示前记录实际覆盖率。
3. 文档中所有“完成”状态均以最终本地验证结果和 GitLab CI 结果为准。

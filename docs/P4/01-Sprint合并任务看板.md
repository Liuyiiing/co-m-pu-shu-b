# Sprint 合并任务看板

## 看板口径

本看板用于 P4 演示交付验收，状态表示进入最终集成验收的交付目标。测试与覆盖率结果以最终本地验证结果为准，CI 会在合并时重新执行后端测试、前端测试和构建。

| 优先级 | 模块 | 任务 | 负责人 | 状态 | 完成标准 |
| --- | --- | --- | --- | --- | --- |
| P0 | 用户管理 | 注册、登录、Bearer token、当前用户 | Backend Worker | Done | 用户可登录并使用 `Authorization: Bearer <access_token>` 调用受保护接口 |
| P0 | 任务 | 发布、列表、筛选、详情 | Backend Worker / Frontend Worker | Done | 任务大厅可浏览、筛选并进入详情 |
| P0 | 订单 | 接单、提交完成、确认完成、状态日志 | Backend Worker / Frontend Worker | Done | 发布者与接单者可走通接单到确认完成主链 |
| P1 | 评价信用 | 双向评价、防重复、信用更新 | Backend Worker / Frontend Worker | Done | 完成订单后双方可评价，信用分和评价计数更新 |
| P1 | 通知 | 关键节点通知、通知列表、已读状态 | Backend Worker / Frontend Worker | Done | 用户可看到接单、完成、确认和评价提醒 |
| P1 | 举报治理 | 任务、评价、用户举报入口与管理员处理 API | Backend Worker / Frontend Worker | Done | 普通用户可提交举报，管理员接口可处理举报 |
| 测试 | 质量保障 | 单测、集成测试、CI 覆盖率报告 | QA Worker / Docs-CI Worker | Done | 后端测试生成 JUnit 与 JaCoCo 报告，前端 CI 执行真实测试脚本 |
| 交付 | 文档演示 | P4 文档、演示说明、AI 协作记录、README 更新 | Docs-CI Worker | Done | `docs/P4` 六份材料齐全，README 指向 P4 运行与验收方式 |

## 合并检查项

| 检查项 | 验收方式 | 结果记录 |
| --- | --- | --- |
| 分支正确 | `git status --short --branch` 显示 `P4` | 见 `05-演示说明.md` 的本地验证记录 |
| 后端主链 | `cd backend && mvn -q test` | 以最终本地验证结果为准 |
| 前端静态检查 | `cd frontend && npm run lint` | 以最终本地验证结果为准 |
| 前端测试 | `cd frontend && npm run test` | 以最终本地验证结果为准 |
| 前端构建 | `cd frontend && npm run build` | 以最终本地验证结果为准 |
| 文档完整性 | CI `docs-structure-check` 检查 P4 六份文档 | 已纳入 `.gitlab-ci.yml` |

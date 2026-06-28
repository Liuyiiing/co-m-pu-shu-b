# CampusHub Frontend

前端是 CampusHub P4 演示工作台，目标是支撑用户登录、任务大厅、任务详情、接单履约、评价、通知和个人主页等主链操作。P4 演示结果以最终本地验证与 GitLab CI 为准。

## 技术栈

| 项目 | 说明 |
| --- | --- |
| 框架 | React |
| 语言 | TypeScript |
| 构建 | Vite |
| 包管理 | npm |
| 静态检查 | ESLint |
| 测试 | Vitest / React Testing Library |

## 安装

```bash
npm ci
```

如果锁文件与本地环境不一致，可使用：

```bash
npm install
```

## 启动

```bash
npm run dev
```

默认开发地址以 Vite 输出为准，通常为：

```text
http://localhost:5173
```

## 后端连接

P4 前端通过 `/api` 访问后端服务。开发环境建议后端运行在：

```text
http://localhost:8080
```

如 Vite 配置中启用 proxy，`/api` 请求会转发到后端；如未启用 proxy，可通过环境变量或 API client 配置后端基础地址。

## 测试与构建

```bash
npm run lint
npm run test
npm run build
```

P4 CI 已把前端测试从 `--if-present` 调整为强制 `npm run test`。如果测试脚本缺失，CI 会失败并提醒前端测试任务尚未合入。

## P4 页面范围

| 页面 | 能力 |
| --- | --- |
| 登录 / 注册 | 用户进入系统并保存会话 |
| 任务大厅 | 任务列表、关键词筛选、分类筛选、状态筛选 |
| 发布任务 | 创建校园互助需求 |
| 任务详情 | 查看任务信息、接单、举报 |
| 订单详情 | 提交完成凭证、确认完成、发起评价 |
| 个人主页 | 当前用户资料、信用分、完成数、评价统计 |
| 通知中心 | 查看通知、标记已读 |

## 协作边界

Docs/CI Worker 本轮没有修改 `frontend/src/**` 或 `frontend/package.json`。前端页面、API client 和测试脚本由前端功能 worker 合入；README 与 CI 记录的是 P4 目标运行方式和验收门禁。

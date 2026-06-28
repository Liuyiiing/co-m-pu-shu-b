# API 规范文档

## 1. 设计目标

本 API 规范基于以下文档整理：

1. [P1 需求规格说明书](E:\compushub\sec-ii-2026\docs\P1\04-需求规格说明书.md)
2. [P1 用例与用户故事](E:\compushub\sec-ii-2026\docs\P1\05-用例与用户故事.md)
3. [P2 体系结构设计文档](E:\compushub\sec-ii-2026\docs\P2\03-体系结构设计文档.md)

设计原则：

1. 使用 RESTful 风格
2. 统一 JSON 请求与响应格式
3. 除注册、登录、刷新 token 外，其余核心接口均要求认证
4. 错误码可追踪、可区分业务错误与系统错误

## 2. 通用规范

### 2.1 Base URL

```text
/api
```

### 2.2 认证方式

除以下接口外，其余接口默认需要在请求头中携带：

```http
Authorization: Bearer <access_token>
```

无需认证的接口：

1. `POST /api/auth/register`
2. `POST /api/auth/login`
3. `POST /api/auth/refresh`

### 2.3 通用响应结构

成功响应：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {},
  "requestId": "b2fcbbd4-28b2-4df0-9b60-19f277f3c188"
}
```

失败响应：

```json
{
  "code": "TASK_NOT_OPEN",
  "message": "当前任务不可接单",
  "data": null,
  "requestId": "7c7edda2-4db1-44db-a18b-318c24a1d9e6"
}
```

### 2.4 通用错误码

| 错误码 | HTTP 状态码 | 说明 |
| --- | --- | --- |
| `SUCCESS` | `200` | 请求成功 |
| `INVALID_PARAM` | `400` | 参数缺失、格式错误或校验失败 |
| `UNAUTHORIZED` | `401` | 未登录或 access token 无效 |
| `FORBIDDEN` | `403` | 无权限执行当前操作 |
| `RESOURCE_NOT_FOUND` | `404` | 资源不存在 |
| `DUPLICATE_STUDENT_NO` | `409` | 学号已注册 |
| `TASK_NOT_OPEN` | `409` | 任务不处于可接单状态 |
| `ORDER_STATE_CONFLICT` | `409` | 当前订单状态不允许执行该动作 |
| `REVIEW_ALREADY_EXISTS` | `409` | 评价已提交，不能重复评价 |
| `REFRESH_TOKEN_INVALID` | `401` | refresh token 已失效或不匹配 |
| `INTERNAL_ERROR` | `500` | 服务内部错误 |

## 3. 核心接口定义

## 3.1 用户注册

- URL：`POST /api/auth/register`
- 说明：创建普通用户账户

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `studentNo` | `string` | 是 | 学号或校内唯一标识 |
| `password` | `string` | 是 | 原始密码，后端入库前加密 |
| `nickname` | `string` | 是 | 昵称 |
| `college` | `string` | 否 | 学院 |
| `phone` | `string` | 否 | 联系电话 |

请求示例：

```json
{
  "studentNo": "2024123456",
  "password": "CampusHub@123",
  "nickname": "小陈",
  "college": "计算机学院",
  "phone": "13800000000"
}
```

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "userId": 1,
    "studentNo": "2024123456",
    "nickname": "小陈",
    "role": "USER"
  },
  "requestId": "req-001"
}
```

常见错误码：

1. `INVALID_PARAM`
2. `DUPLICATE_STUDENT_NO`
3. `INTERNAL_ERROR`

## 3.2 用户登录

- URL：`POST /api/auth/login`
- 说明：校验账号密码并签发双 token

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `studentNo` | `string` | 是 | 学号 |
| `password` | `string` | 是 | 密码 |

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "userId": 1,
    "accessToken": "jwt-access-token",
    "expiresIn": 900,
    "refreshToken": "opaque-refresh-token",
    "refreshExpiresIn": 604800
  },
  "requestId": "req-002"
}
```

常见错误码：

1. `INVALID_PARAM`
2. `UNAUTHORIZED`
3. `INTERNAL_ERROR`

## 3.3 刷新访问令牌

- URL：`POST /api/auth/refresh`
- 说明：使用 Redis 中保存的 refresh token 换取新的 access token

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `refreshToken` | `string` | 是 | 登录时获取的长时 token |

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "accessToken": "new-jwt-access-token",
    "expiresIn": 900
  },
  "requestId": "req-003"
}
```

常见错误码：

1. `INVALID_PARAM`
2. `REFRESH_TOKEN_INVALID`

## 3.4 发布需求

- URL：`POST /api/tasks`
- 说明：需求方发布互助任务

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `title` | `string` | 是 | 任务标题 |
| `description` | `string` | 是 | 任务描述 |
| `category` | `string` | 是 | 任务分类 |
| `location` | `string` | 否 | 地点 |
| `expectedTime` | `string(datetime)` | 否 | 期望完成时间 |
| `reward` | `number` | 是 | 报酬 |

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "taskId": 101,
    "businessStatus": "OPEN"
  },
  "requestId": "req-004"
}
```

常见错误码：

1. `INVALID_PARAM`
2. `UNAUTHORIZED`

## 3.5 浏览需求列表

- URL：`GET /api/tasks`
- 说明：按分类、状态和分页条件查询任务列表

查询参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `category` | `string` | 否 | 分类过滤 |
| `status` | `string` | 否 | 状态过滤 |
| `keyword` | `string` | 否 | 标题或描述关键字 |
| `pageNum` | `integer` | 否 | 页码，默认 1 |
| `pageSize` | `integer` | 否 | 每页条数，默认 10 |

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "total": 2,
    "pageNum": 1,
    "pageSize": 10,
    "records": [
      {
        "taskId": 101,
        "title": "帮忙代取快递",
        "category": "ERRAND",
        "reward": 5,
        "businessStatus": "OPEN",
        "requesterNickname": "小陈"
      }
    ]
  },
  "requestId": "req-005"
}
```

常见错误码：

1. `INVALID_PARAM`

## 3.6 接单

- URL：`POST /api/tasks/{taskId}/accept`
- 说明：服务方对处于 `OPEN` 状态的任务发起接单

路径参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `taskId` | `long` | 是 | 任务 ID |

请求体：

```json
{}
```

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "orderId": 5001,
    "taskId": 101,
    "orderStatus": "ACCEPTED",
    "taskStatus": "IN_PROGRESS"
  },
  "requestId": "req-006"
}
```

常见错误码：

1. `UNAUTHORIZED`
2. `FORBIDDEN`
3. `TASK_NOT_OPEN`
4. `ORDER_STATE_CONFLICT`

## 3.7 查看订单详情

- URL：`GET /api/orders/{orderId}`
- 说明：需求方和接单服务方都可查看订单详情与状态轨迹

路径参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `orderId` | `long` | 是 | 订单 ID |

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "orderId": 5001,
    "taskId": 101,
    "requesterId": 1,
    "providerId": 23,
    "orderStatus": "PENDING_CONFIRM",
    "taskStatus": "PENDING_CONFIRM",
    "completionProofs": [
      {
        "proofType": "IMAGE",
        "storageUrl": "https://oss.example.com/proof/1.png"
      }
    ],
    "statusLogs": [
      {
        "fromStatus": "IN_PROGRESS",
        "toStatus": "PENDING_CONFIRM",
        "actionType": "SUBMIT_COMPLETION"
      }
    ]
  },
  "requestId": "req-007"
}
```

常见错误码：

1. `UNAUTHORIZED`
2. `FORBIDDEN`
3. `RESOURCE_NOT_FOUND`

## 3.8 提交评价

- URL：`POST /api/orders/{orderId}/reviews`
- 说明：任务完成后，双方可各自提交一次评价

路径参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `orderId` | `long` | 是 | 订单 ID |

请求参数：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `revieweeId` | `long` | 是 | 被评价人 ID |
| `rating` | `integer` | 是 | 评分，1-5 |
| `content` | `string` | 否 | 评价内容 |

成功响应 `200`：

```json
{
  "code": "SUCCESS",
  "message": "ok",
  "data": {
    "reviewId": 9001,
    "orderId": 5001,
    "rating": 5
  },
  "requestId": "req-008"
}
```

常见错误码：

1. `UNAUTHORIZED`
2. `FORBIDDEN`
3. `ORDER_STATE_CONFLICT`
4. `REVIEW_ALREADY_EXISTS`

## 4. 参数校验要求

1. `studentNo` 不能为空，长度建议 6-32。
2. `password` 至少 8 位，必须包含字母和数字。
3. `title` 长度建议 1-128。
4. `reward` 不能为负数。
5. `rating` 只能取 1-5。
6. `expectedTime` 不能早于当前时间过多，避免发布无效任务。

## 5. AI 辅助实验记录

### 5.1 AI 生成的 OpenAPI 草稿片段

```yaml
paths:
  /task/list:
    get:
      summary: list tasks
  /task/accept:
    post:
      summary: accept task
  /review/add:
    post:
      summary: add review
```

### 5.2 审查中发现的问题

| 问题类型 | AI 草稿问题 | 人工修正 |
| --- | --- | --- |
| 接口命名不一致 | 使用 `/task/list`、`/review/add` 这类风格不统一的路径 | 统一改为 RESTful 风格，如 `/api/tasks`、`/api/orders/{orderId}/reviews` |
| 缺少错误处理 | 未定义业务冲突和权限错误码 | 补充 `TASK_NOT_OPEN`、`FORBIDDEN`、`REVIEW_ALREADY_EXISTS` 等错误码 |
| 参数校验不完整 | 未约束评分范围、任务标题长度、reward 非负 | 在文档中增加参数校验要求 |
| 安全问题 | 未标明哪些接口需要认证 | 补充 Bearer Token 认证要求与 refresh token 规则 |

## 6. 当前设计结论

1. API 命名统一以资源为中心，而不是以页面动作命名。
2. 订单详情接口采用 `/api/orders/{orderId}`，因为进入履约阶段后业务中心已从“任务”转向“订单关系”。
3. 评价接口挂在订单资源下，更符合“评价建立在一次实际履约完成后”的业务语义。

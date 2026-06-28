# SOLID 检查清单

## 1. 实验说明

本实验模拟“让 AI 先生成一版看起来完整、但未经人工审查的详细设计”，再由团队基于 SOLID 原则逐条检查，识别 AI 在设计层面常见的结构性问题。

## 2. AI 原始设计摘要

AI 原始版本中主要出现了以下设计：

1. 设计了一个 `PlatformManager`，同时负责注册登录、任务发布、接单、通知、评价和举报。
2. 将任务状态迁移写在 `TaskService` 的 `switch(action)` 中。
3. 通过 `AdminUser extends User` 并重写普通用户方法来实现管理员权限。
4. 定义了一个超大的 `PlatformService` 接口，包含十余个跨模块方法。
5. `OrderService` 直接依赖 `RedisClient`、`MySqlTaskMapper` 等具体实现。

这些设计“能写出来”，但不适合作为后续编码依据。

## 3. SOLID 检查表

| SOLID 原则 | 检查问题 | AI 设计是否违反 | 违反说明 | 修正方案 |
| --- | --- | --- | --- | --- |
| S - 单一职责 | 有没有类承担了过多职责？ | 是 | `PlatformManager` 同时处理认证、任务、订单、通知和举报，职责严重混杂 | 拆分为 `AuthService`、`TaskService`、`OrderService`、`ReviewService`、`NotificationService`、`ReportService` |
| O - 开闭原则 | 新增需求类型是否需要修改现有代码？ | 是 | AI 将状态流转写成 `switch(action)`，新增状态或动作时必须修改原有服务逻辑 | 引入 `TaskStateHandler` 状态处理器体系，用状态模式扩展 |
| L - 里氏替换 | 子类是否可以替换父类使用？ | 是 | `AdminUser extends User` 后覆盖 `acceptTask()` 等方法并抛异常，导致子类不能稳定替换父类 | 取消用继承表达角色差异，改为 `User.role` + 授权策略控制 |
| I - 接口隔离 | 有没有接口太“胖”，包含了不需要的方法？ | 是 | `PlatformService` 接口过大，任务、评价、举报调用方被迫依赖无关方法 | 拆成小接口：`AuthService`、`TaskService`、`OrderService`、`ReportService` 等 |
| D - 依赖倒转 | 高层模块是否直接依赖了低层模块的具体实现？ | 是 | `OrderService` 直接 `new RedisClient()`、直接调用 `MySqlTaskMapper` 具体类，不利于替换实现和测试 | 引入 `TokenStore`、`TaskRepository`、`OrderRepository` 等抽象，业务层依赖接口 |

## 4. 违规统计

- AI 原始设计中识别出的明显 SOLID 违规点：**5 处**
- 其中最严重的问题：**单一职责失控导致的巨型服务类**

原因：

1. 一旦把认证、任务、订单、通知、举报挤在一个服务里，后续任何需求变化都会影响同一核心类。
2. 这种结构会直接拖垮可测试性和可维护性。

## 5. 修正后的设计结果

修正后的设计已经体现在 [01-核心类图与设计模式.md](E:\compushub\sec-ii-2026\docs\P3\01-核心类图与设计模式.md) 中，关键变化如下：

1. 按业务域拆分服务接口与实现类。
2. 认证缓存通过 `TokenStore` 抽象到 Redis。
3. 状态流转通过状态模式进行隔离。
4. 通知实体组装通过工厂模式统一。
5. 用户角色通过字段与授权控制表达，而不是错误地使用继承层次。

## 6. AI 设计缺陷注入实验结论

1. AI 很擅长快速给出“能跑通逻辑”的类草图，但容易为了省事把多个职责堆进同一个类。
2. 如果 Prompt 只强调“生成完整类图”，AI 往往更关心覆盖功能，而不关心设计质量。
3. 在设计阶段，人工最重要的价值不是补充更多类，而是控制边界、收敛职责并修正错误抽象。

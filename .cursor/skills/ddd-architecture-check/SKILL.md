---
name: ddd-architecture-check
description: Checks whether Java backend code structure conforms to the project's DDD layered architecture defined in Agent.md, covering directory layout, naming conventions, layer responsibilities, cross-layer dependencies, MapStruct conversion, and inner-class restrictions. Use when the user asks to review, audit, check, verify, or validate the project's architecture, DDD layering, layered structure, or code compliance; or mentions DDD 架构检查, 分层检查, 架构审查, 代码规范检查.
---

# DDD 架构合规性检查

本项目遵循 `Agent.md` 定义的 DDD 分层架构。此 skill 用于在新增/修改代码后，系统化检查是否符合架构规范。

## 使用前提

- 项目基线规范文件：`Agent.md`（第 14-21 行分层原则）和 `.cursor/rules/java-layered-architecture.mdc`
- 目标 Java 源码根目录：`src/main/java/**`
- 适用技术栈：SpringBoot + MyBatis + Lombok + MapStruct

## 检查流程

按顺序执行 6 大类检查，每类失败项都记录到最终报告中。

### 检查清单

```
任务进度：
- [ ] 1. 目录结构检查（分层目录是否齐备）
- [ ] 2. 命名规范检查（DO/DTO/VO/Service/ServiceImpl/Mapper）
- [ ] 3. 分层职责检查（每层做自己该做的事）
- [ ] 4. 跨层依赖检查（依赖方向 + 对外不暴露 DO）
- [ ] 5. 对象转换检查（必须用 MapStruct）
- [ ] 6. 内部类检查（禁止内部类承载业务）
```

> 详细判定规则见 [CHECKLIST.md](CHECKLIST.md)，正反例见 [EXAMPLES.md](EXAMPLES.md)。

### 第 1 步：目录结构检查

标准 DDD 目录（缺一即为违规）：

```
src/main/java/<base>/
├── controller/          # 接入层（含 vo/ 子包存放 VO）
├── application/         # 应用层（含 impl/ 与 dto/ 子包）
├── domain/              # 领域层（含 service/ 与 model/ 子包，model 放 DO）
├── infrastructure/      # 基础设施层（含 mapper/ 子包）
├── convert/             # MapStruct 转换器
├── common/              # 通用组件（exception/handler/model）
└── testcontroller/      # 独立隔离的测试 Controller
```

使用 `Glob` 列出 `src/main/java/**/*.java`，按包路径归类。任一层缺失或存在非法包名（如业务代码散落在 `util/`、`helper/`）都记为违规。

### 第 2 步：命名规范检查

| 文件类型        | 命名规则                       | 位置约束                            |
| --------------- | ------------------------------ | ----------------------------------- |
| 数据库实体      | `XxxDO` 或 `XxxEntity`         | `domain/model/`                     |
| 入参传输对象    | `XxxDTO`                       | `application/dto/`                  |
| 对外响应对象    | `XxxVO`                        | `controller/vo/`                    |
| 业务服务接口    | `XxxService` / `XxxApplicationService` | `application/` 或 `domain/service/` |
| 业务服务实现    | `XxxServiceImpl`               | `application/impl/`                 |
| 数据访问接口    | `XxxMapper`                    | `infrastructure/mapper/`            |
| 对象转换器      | `XxxConvert` / `XxxConverter`  | `convert/`                          |

使用 `Grep` 搜索 `class\s+\w+` 与 `interface\s+\w+`，对照上表校验后缀与所在目录。

### 第 3 步：分层职责检查

对每一层执行针对性扫描：

- **Controller**（在 `controller/` 下的类）
  - 禁止出现：`@Transactional`、直接 SQL 拼接、业务判断分支超过 2 层
  - 禁止注入：`XxxMapper`（只能注入 `Service`）
  - 检查正则：`@Autowired[\s\S]*Mapper` 在 Controller 中出现即违规
- **Service 接口**（`application/`、`domain/service/` 中的 `interface`）
  - 必须是 `interface`，不得包含业务逻辑实现
- **ServiceImpl**（`application/impl/`）
  - 必须实现对应 Service 接口
  - 禁止直接写 SQL（搜索 `@Select`/`@Insert`/`@Update`/`@Delete` 注解）
- **Mapper**（`infrastructure/mapper/`）
  - 必须是 `interface`，只声明 CRUD 方法
  - 禁止承载业务编排（方法名不得出现 `calculate`、`process`、`handle` 等业务动词）
- **DO**（`domain/model/`）
  - 字段必须严格映射表结构，禁止出现 `@JsonProperty` 等序列化注解
- **DTO/VO**
  - 禁止继承 DO，禁止持有 DO 字段

### 第 4 步：跨层依赖检查

依赖方向必须向下：`Controller → Application → Domain → Infrastructure`

对每个 Java 文件检查 `import` 语句：

| 文件所在层     | 禁止 import 的包                             |
| -------------- | -------------------------------------------- |
| `controller/`  | `infrastructure.mapper.*`、`domain.model.*`（不得出现在方法返回值） |
| `domain/`      | `controller.*`、`application.*`              |
| `infrastructure/` | `controller.*`、`application.*`、`domain.service.*` |

**对外不暴露 DO**：扫描 `controller/` 下所有方法签名，若返回类型或 `@RequestBody` 参数类型是 `*DO` 则违规（应使用 VO/DTO）。

### 第 5 步：对象转换检查

- 必须存在 `convert/` 包且包含 `@Mapper`（MapStruct）注解的转换器
- 在 Service/ServiceImpl 中搜索 `\.set[A-Z]\w+\(.*\.get[A-Z]\w+\(\)` 连续 3 次以上的手动拷贝，视为违规
- DTO ↔ DO、DO ↔ VO 的转换必须由 MapStruct 生成

### 第 6 步：内部类检查

搜索所有 Java 文件中 `class\s+\w+` 出现次数大于 1 的文件：

- 允许：文件顶层 1 个类 + 0 个内部类
- 违规：任何承载业务的 `private class` / `static class`（枚举与 Lombok `@Builder` 生成的 Builder 不算）

## 报告输出模板

完成全部检查后，**先输出概览清单，再输出详细报告**。

### 第一部分：概览清单

```markdown
## DDD 架构检查概览

- [x] 1. 目录结构       （通过）
- [ ] 2. 命名规范       （发现 2 项问题）
- [x] 3. 分层职责       （通过）
- [ ] 4. 跨层依赖       （发现 1 项问题）
- [x] 5. 对象转换       （通过）
- [x] 6. 内部类         （通过）

总计：3 项违规（🔴 1 / 🟡 2 / 🟢 0）
```

### 第二部分：详细报告

每一条违规按下面格式输出（严格使用表情符号作为严重级别）：

```markdown
### 🔴 Critical | 跨层依赖违规

- **文件**：`src/main/java/com/example/test/controller/UserQueryController.java:23`
- **问题**：Controller 直接注入了 `UserMapper`，违反 `Controller → Application → Domain → Infrastructure` 的依赖方向。
- **规范依据**：Agent.md 第 16 行 "Controller：只负责请求接收、参数接收、响应封装、路由转发"
- **修复建议**：移除 `UserMapper` 注入，改为注入 `UserQueryApplicationService`，由应用层编排调用 Mapper。
- **参考示例**：见 EXAMPLES.md 的 "Controller 正确写法"
```

### 严重级别判定

| 级别            | 典型场景                                             |
| --------------- | ---------------------------------------------------- |
| 🔴 Critical     | 跨层依赖错乱、Controller 暴露 DO、ServiceImpl 写 SQL |
| 🟡 Suggestion   | 命名不规范、转换未使用 MapStruct、目录位置偏差       |
| 🟢 Nice to have | 注释缺失、包结构可进一步拆分                         |

## 交付约束

- **仅给出修复建议和样例代码片段**，不得直接修改用户源码。
- 若项目某层尚未产生代码（如新项目骨架），对"目录缺失"仅提示为 🟡，不升级为 🔴。
- 检查完毕若全部通过，输出一句话：`✅ DDD 架构检查通过，代码结构符合 Agent.md 规范。`

## 参考资料

- 完整检查规则见 [CHECKLIST.md](CHECKLIST.md)
- 正反例与修复模板见 [EXAMPLES.md](EXAMPLES.md)

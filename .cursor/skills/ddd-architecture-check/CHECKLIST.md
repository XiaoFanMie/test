# DDD 架构详细检查项清单

本清单是 `SKILL.md` 的完整判定依据，逐条对应 `Agent.md` 第 14-21 行与 `.cursor/rules/java-layered-architecture.mdc`。

## 1. 目录结构

| 编号  | 检查项                                                | 严重级别 |
| ----- | ----------------------------------------------------- | -------- |
| 1.1   | `controller/` 目录存在                                | 🔴        |
| 1.2   | `controller/vo/` 子目录存在（有 VO 时）                | 🟡        |
| 1.3   | `application/` 目录存在                               | 🔴        |
| 1.4   | `application/impl/` 子目录存在                        | 🔴        |
| 1.5   | `application/dto/` 子目录存在（有 DTO 时）             | 🟡        |
| 1.6   | `domain/service/` 子目录存在（有领域服务时）           | 🟡        |
| 1.7   | `domain/model/` 子目录存在（有 DO 时）                 | 🔴        |
| 1.8   | `infrastructure/mapper/` 子目录存在                   | 🔴        |
| 1.9   | `convert/` 目录存在（项目有对象转换时）                | 🟡        |
| 1.10  | `common/` 目录存在（含 exception/handler/model）       | 🟡        |
| 1.11  | `testcontroller/` 目录存在（交付测试 Controller 时）   | 🟡        |
| 1.12  | 无业务代码散落到非标准目录（如 `utils/`、`helpers/`）   | 🟡        |

## 2. 命名规范

| 编号  | 检查项                                                           | 严重级别 |
| ----- | ---------------------------------------------------------------- | -------- |
| 2.1   | 数据库实体以 `DO` 或 `Entity` 结尾                               | 🟡        |
| 2.2   | DTO 以 `DTO` 结尾，VO 以 `VO` 结尾                              | 🟡        |
| 2.3   | Service 接口以 `Service` / `ApplicationService` / `DomainService` 结尾 | 🟡        |
| 2.4   | ServiceImpl 以 `ServiceImpl` 结尾                                | 🟡        |
| 2.5   | Mapper 以 `Mapper` 结尾                                          | 🔴        |
| 2.6   | Controller 以 `Controller` 结尾                                  | 🟡        |
| 2.7   | Convert 以 `Convert` / `Converter` 结尾，并带 `@Mapper`          | 🟡        |
| 2.8   | 类名与所在层一致（如 `UserDO` 不应在 `application/dto/`）         | 🔴        |

## 3. 分层职责

### 3.1 Controller 层

| 编号   | 检查项                                              | 严重级别 |
| ------ | --------------------------------------------------- | -------- |
| 3.1.1  | 不含 `@Transactional` 注解                          | 🔴        |
| 3.1.2  | 不注入 `XxxMapper`                                  | 🔴        |
| 3.1.3  | 方法返回值不是 `XxxDO`（应为 `VO` 或 `ApiResponse<VO>`） | 🔴        |
| 3.1.4  | `@RequestBody` 参数类型不是 `XxxDO`                  | 🔴        |
| 3.1.5  | 方法体不超过 15 行，仅做参数接收 + Service 调用 + 封装响应 | 🟡        |
| 3.1.6  | 不包含 SQL 字符串或 `@Select/@Insert/@Update/@Delete` | 🔴        |

### 3.2 Service（接口）

| 编号   | 检查项                                              | 严重级别 |
| ------ | --------------------------------------------------- | -------- |
| 3.2.1  | 必须声明为 `interface`                              | 🔴        |
| 3.2.2  | 接口方法签名不包含 `DO` 类型作为入参或出参（应用服务应返回 DTO/VO） | 🟡        |

### 3.3 ServiceImpl

| 编号   | 检查项                                              | 严重级别 |
| ------ | --------------------------------------------------- | -------- |
| 3.3.1  | 必须 `implements` 对应 Service 接口                 | 🔴        |
| 3.3.2  | 事务注解 `@Transactional` 只出现在 ServiceImpl 层    | 🟡        |
| 3.3.3  | 不直接写 SQL（无 `@Select/@Insert/@Update/@Delete`） | 🔴        |
| 3.3.4  | 对象转换必须调用 `convert/` 包中的 MapStruct 转换器  | 🟡        |

### 3.4 Mapper / DAO

| 编号   | 检查项                                              | 严重级别 |
| ------ | --------------------------------------------------- | -------- |
| 3.4.1  | 必须声明为 `interface` 并带 `@Mapper` 注解          | 🔴        |
| 3.4.2  | 方法名仅使用 CRUD 动词（`select/insert/update/delete/count/list`） | 🟡        |
| 3.4.3  | 不出现业务动词（`calculate/process/handle/audit`）  | 🔴        |
| 3.4.4  | 入参出参类型是 `DO` 或基本类型，禁止 `VO`           | 🟡        |

### 3.5 DO（数据库实体）

| 编号   | 检查项                                              | 严重级别 |
| ------ | --------------------------------------------------- | -------- |
| 3.5.1  | 字段与数据库列 1:1 映射                             | 🔴        |
| 3.5.2  | 不含 `@JsonProperty`、`@JsonIgnore` 等对外序列化注解 | 🟡        |
| 3.5.3  | 不继承 VO/DTO，也不被 VO/DTO 继承                   | 🔴        |

### 3.6 DTO / VO

| 编号   | 检查项                                              | 严重级别 |
| ------ | --------------------------------------------------- | -------- |
| 3.6.1  | 不继承 DO                                           | 🔴        |
| 3.6.2  | 不包含 DO 类型字段                                  | 🔴        |
| 3.6.3  | 使用 Lombok `@Data` 而非手写 get/set                | 🟡        |

## 4. 跨层依赖

依赖方向：`Controller → Application → Domain → Infrastructure`（单向向下）

| 编号  | 检查项                                              | 严重级别 |
| ----- | --------------------------------------------------- | -------- |
| 4.1   | `controller/` 不 import `infrastructure.mapper.*`   | 🔴        |
| 4.2   | `controller/` 不在对外返回/入参中使用 `domain.model.*DO` | 🔴        |
| 4.3   | `domain/` 不 import `controller.*` 与 `application.*` | 🔴        |
| 4.4   | `infrastructure/` 不 import `controller.*`、`application.*`、`domain.service.*` | 🔴        |
| 4.5   | 同层之间不循环依赖                                  | 🔴        |
| 4.6   | `common/` 不依赖业务层（controller/application/domain/infrastructure） | 🟡        |

## 5. 对象转换

| 编号  | 检查项                                              | 严重级别 |
| ----- | --------------------------------------------------- | -------- |
| 5.1   | 存在 `convert/` 包，至少含一个 `@Mapper` 注解类     | 🟡        |
| 5.2   | DO ↔ DTO、DO ↔ VO 转换全部通过 MapStruct           | 🟡        |
| 5.3   | 业务代码中不出现连续 3 次以上手动 `set/get` 拷贝    | 🟡        |
| 5.4   | Convert 类使用 `Mappers.getMapper()` 或 `@Mapper(componentModel = "spring")` 规范声明 | 🟡        |

## 6. 内部类限制

| 编号  | 检查项                                              | 严重级别 |
| ----- | --------------------------------------------------- | -------- |
| 6.1   | Java 文件内无承载业务逻辑的 `private class`/`static class` | 🔴        |
| 6.2   | 允许的内部类型：`enum`、Lombok 生成的 Builder、常量接口 | -        |

## 判定优先级

扫描时按从上至下的顺序，一旦命中 🔴 条目必须记录；🟡 条目可合并输出同类问题。

# 用户查询后端

一个基于 Spring Boot 4 + MyBatis + MySQL 的用户查询后端示例，遵循 `Controller -> ApplicationService -> DomainService -> Mapper` 分层，使用 Lombok、MapStruct、统一异常处理。

## 运行环境

- JDK 17+
- Maven 3.9+
- MySQL 8.x（本地需提前建库 `test_db`）

## 启动步骤

1. 初始化数据库（首次启动前执行一次）：
   - 在 MySQL 中创建数据库 `test_db`
   - 执行 `src/main/resources/schema.sql`
   - 执行 `src/main/resources/data.sql`
2. 修改 `src/main/resources/application.yml` 中的数据库账号密码
3. 启动应用：`./mvnw spring-boot:run`

> 若希望应用启动时自动执行 schema/data SQL，可将 `application.yml` 中的 `spring.sql.init.mode` 改为 `always`。

## 接口说明

### 按 ID 查询用户

```
GET /api/users/{id}
```

示例：`GET /api/users/1`

成功返回：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 1,
    "name": "张三",
    "phone": "13800000001",
    "email": "zhangsan@example.com",
    "createTime": "2024-01-01T10:00:00"
  }
}
```

### 按姓名模糊分页查询

```
GET /api/users?name={name}&pageNo={pageNo}&pageSize={pageSize}
```

- `name`：可选，姓名关键词（模糊匹配）
- `pageNo`：页号，默认 1，最小 1
- `pageSize`：每页数量，默认 10，最大 100（由领域层强制限制）

返回结构：
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 2,
    "pageNo": 1,
    "pageSize": 10,
    "records": [ ... ]
  }
}
```

### 响应约定

- `code = 0`：成功
- `code = 40001`：参数非法
- `code = 40401`：数据不存在
- `code = 50000`：系统异常
- `code = 50001`：业务异常

## 独立测试 Controller

`/test/users/**` 路径下提供一组与业务接口隔离的测试入口，仅用于联调验证，不可用于生产：

- `GET /test/users/ping` -> 健康检查
- `GET /test/users/{id}` -> 按 ID 查询
- `GET /test/users` -> 分页查询

## 分层与规范

- `controller`：仅做参数校验 + 调用 Application Service
- `application` / `application.impl`：用例编排（`UserQueryApplicationService` + `Impl`）
- `domain/service`：查询业务规则（分页边界、默认值、最大 pageSize）
- `infrastructure/mapper` + `resources/mapper`：MyBatis 数据访问
- `convert`：MapStruct 做 DO/VO 转换，禁止手工 set 拷贝
- `common/exception` + `common/handler`：统一业务异常 + 全局异常处理
- `common/model`：统一响应 `ApiResponse` 与分页 `PageResult`

## 运行测试

```
./mvnw test
```

测试基于 JUnit5 + SpringBootTest + H2（MySQL 兼容模式），覆盖：

- 对象转换 (`UserConvertTest`)
- 全局异常处理 (`GlobalExceptionHandlerTest`)
- 领域服务分页/参数规则 (`UserDomainQueryServiceTest`)
- 应用服务编排 (`UserQueryApplicationServiceImplTest`)
- Mapper 查询与分页 (`UserMapperIntegrationTest`)
- 控制层端到端 (`UserQueryControllerIntegrationTest`)

## 功能验收 Checklist

### 代码规范检查项

- [x] 代码严格按 `Controller -> ApplicationService -> DomainService -> Mapper` 分层
- [x] 接口命名使用 `XxxService`、实现类使用 `XxxServiceImpl`
- [x] 所有 POJO 使用 Lombok `@Data`，未手写 get/set
- [x] `UserDO -> UserVO` 一律通过 `UserConvert`（MapStruct）
- [x] 统一异常通过 `BusinessException` + `GlobalExceptionHandler`
- [x] 未使用内部类承载业务
- [x] 统一 4 空格缩进

### 功能点检查项

- [x] `GET /api/users/{id}` 正常查询、未找到、参数非法三类返回
- [x] `GET /api/users` 支持姓名模糊 + 分页 + 空结果
- [x] 领域服务对 `pageNo`/`pageSize` 做默认值与最大值限制（最大 100）
- [x] 应用服务不写 SQL、不手工 set 拷贝
- [x] 全局异常覆盖业务异常、参数异常、系统异常
- [x] 独立测试 Controller 可用于联调，不侵入业务代码

### 边界校验检查项

- [x] `id <= 0` 或为 null 返回 `PARAM_INVALID`
- [x] `id` 不存在返回 `DATA_NOT_FOUND`
- [x] `pageNo <= 0` 返回 `PARAM_INVALID`
- [x] `pageSize` 超过 100 时被截断到 100
- [x] `name` 参数前后空白会被去除（`trim`）
- [x] `name` 为空时分页查询返回全部数据（受分页限制）
- [x] H2 测试环境通过 `NON_KEYWORDS=USER` 避免保留字冲突

## 注意事项

- 生产环境配置使用 MySQL，测试默认 H2，不要误把测试配置带到生产
- 独立测试 Controller 仅用于联调，生产环境建议通过 Profile/包扫描过滤关闭

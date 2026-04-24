# DDD 架构正反例与修复示例

本文件提供针对常见违规场景的前后对比，便于在报告中附参考代码片段。

## 1. Controller 正确写法

### ❌ 反例：Controller 直接注入 Mapper + 返回 DO

```java
@RestController
@RequestMapping("/user")
public class UserQueryController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/{id}")
    public UserDO getById(@PathVariable Long id) {
        return userMapper.selectById(id);
    }
}
```

**问题**：
- 🔴 跨层依赖：Controller 直接依赖 Infrastructure 层 `UserMapper`
- 🔴 对外暴露 DO：返回 `UserDO` 违反 "DTO/VO 与数据库实体隔离"

### ✅ 正例：注入应用服务 + 返回 VO

```java
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserQueryController {

    private final UserQueryApplicationService userQueryApplicationService;

    @GetMapping("/{id}")
    public ApiResponse<UserVO> getById(@PathVariable Long id) {
        UserVO vo = userQueryApplicationService.getById(id);
        return ApiResponse.success(vo);
    }
}
```

## 2. ServiceImpl 正确写法

### ❌ 反例：ServiceImpl 直接写 SQL + 手动 set 拷贝

```java
@Service
public class UserQueryApplicationServiceImpl implements UserQueryApplicationService {

    @Select("SELECT * FROM user WHERE id = #{id}")
    UserDO rawSelect(Long id);

    @Override
    public UserVO getById(Long id) {
        UserDO doObj = rawSelect(id);
        UserVO vo = new UserVO();
        vo.setId(doObj.getId());
        vo.setName(doObj.getName());
        vo.setAge(doObj.getAge());
        vo.setEmail(doObj.getEmail());
        return vo;
    }
}
```

**问题**：
- 🔴 ServiceImpl 写 SQL（违反 `Mapper/DAO：仅做数据库 CRUD 操作`）
- 🟡 手动 set 拷贝超过 3 次，未使用 MapStruct

### ✅ 正例：委派 Mapper + 使用 MapStruct

```java
@Service
@RequiredArgsConstructor
public class UserQueryApplicationServiceImpl implements UserQueryApplicationService {

    private final UserDomainQueryService userDomainQueryService;
    private final UserConvert userConvert;

    @Override
    public UserVO getById(Long id) {
        UserDO userDO = userDomainQueryService.findById(id);
        return userConvert.toVO(userDO);
    }
}
```

## 3. Mapper 正确写法

### ❌ 反例：Mapper 承载业务动词

```java
@Mapper
public interface UserMapper {
    UserDO selectById(Long id);
    List<UserDO> processActiveUsersAndCalculateScore();
}
```

**问题**：🔴 `processActiveUsersAndCalculateScore` 包含业务动词，违反 "Mapper 仅做 CRUD"。

### ✅ 正例：纯 CRUD 命名

```java
@Mapper
public interface UserMapper {
    UserDO selectById(Long id);
    List<UserDO> selectActiveUsers();
    int updateScoreById(@Param("id") Long id, @Param("score") Integer score);
}
```

业务编排（筛选 + 计算）放入 ServiceImpl。

## 4. DO / DTO / VO 隔离

### ❌ 反例：VO 继承 DO

```java
public class UserVO extends UserDO {
    private String displayName;
}
```

**问题**：🔴 违反 "DTO/VO 与数据库实体隔离"。数据库字段变更会穿透到对外响应。

### ✅ 正例：独立字段 + MapStruct 转换

```java
@Data
public class UserVO {
    private Long id;
    private String displayName;
    private String email;
}

@Mapper(componentModel = "spring")
public interface UserConvert {
    @Mapping(source = "name", target = "displayName")
    UserVO toVO(UserDO userDO);
}
```

## 5. 内部类限制

### ❌ 反例：ServiceImpl 内置业务内部类

```java
@Service
public class UserQueryApplicationServiceImpl implements UserQueryApplicationService {

    private static class UserScoreCalculator {
        int calculate(UserDO user) { /* 业务逻辑 */ }
    }

    @Override
    public Integer getScore(Long id) {
        UserDO doObj = userMapper.selectById(id);
        return new UserScoreCalculator().calculate(doObj);
    }
}
```

**问题**：🔴 `UserScoreCalculator` 是承载业务的内部类，违反 "禁止使用内部类"。

### ✅ 正例：抽出独立领域服务

```java
@Service
@RequiredArgsConstructor
public class UserScoreDomainService {
    public int calculate(UserDO user) { /* 业务逻辑 */ }
}

@Service
@RequiredArgsConstructor
public class UserQueryApplicationServiceImpl implements UserQueryApplicationService {

    private final UserMapper userMapper;
    private final UserScoreDomainService userScoreDomainService;

    @Override
    public Integer getScore(Long id) {
        UserDO userDO = userMapper.selectById(id);
        return userScoreDomainService.calculate(userDO);
    }
}
```

## 6. 跨层依赖典型错误

### ❌ 反例：Domain 反向依赖 Application

```java
package com.example.test.domain.service;

import com.example.test.application.dto.UserQueryDTO; // 🔴 反向依赖

public interface UserDomainQueryService {
    UserDO findByQuery(UserQueryDTO dto);
}
```

**问题**：🔴 Domain 层不允许 `import application.*`，应在 Application 层完成 DTO → 查询参数的拆解后再调用 Domain。

### ✅ 正例：Domain 仅暴露原子能力

```java
package com.example.test.domain.service;

public interface UserDomainQueryService {
    UserDO findById(Long id);
    List<UserDO> findByStatus(Integer status);
}
```

Application 层负责组合 Domain 的原子能力：

```java
@Override
public PageResult<UserVO> query(UserQueryDTO dto) {
    List<UserDO> list = userDomainQueryService.findByStatus(dto.getStatus());
    return PageResult.of(userConvert.toVOList(list), list.size());
}
```

## 修复建议话术模板

在报告中给修复建议时统一使用：

> **修复建议**：<一句话说明怎么改>
>
> **参考代码**：见 EXAMPLES.md 第 X 节
>
> **预计影响范围**：<改动涉及的文件数 + 是否需要数据库/接口兼容>

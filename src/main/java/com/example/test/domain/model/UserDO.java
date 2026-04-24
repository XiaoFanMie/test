package com.example.test.domain.model;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户领域对象：与数据库 user 表对应。
 */
@Data
public class UserDO {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

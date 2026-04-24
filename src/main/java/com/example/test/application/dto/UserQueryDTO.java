package com.example.test.application.dto;

import lombok.Data;

/**
 * 用户查询传输对象：承载应用层的查询参数，经领域规则修正后传入持久层。
 */
@Data
public class UserQueryDTO {
    private String name;
    private Integer pageNo;
    private Integer pageSize;
    private Integer offset;
}

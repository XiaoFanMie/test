package com.example.test.controller.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户接口输出对象：对外屏蔽持久层字段细节。
 */
@Data
public class UserVO {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private LocalDateTime createTime;
}

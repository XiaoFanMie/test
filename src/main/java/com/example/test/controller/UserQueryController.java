package com.example.test.controller;

import com.example.test.application.UserQueryApplicationService;
import com.example.test.application.dto.UserQueryDTO;
import com.example.test.common.model.ApiResponse;
import com.example.test.common.model.PageResult;
import com.example.test.controller.vo.UserVO;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户查询控制层：仅做入参校验、调用应用服务与响应封装。
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserQueryController {

    private final UserQueryApplicationService userQueryApplicationService;

    /**
     * 根据用户 ID 查询单个用户信息。
     */
    @GetMapping("/{id}")
    public ApiResponse<UserVO> getUserById(
            @PathVariable("id") @NotNull @Min(value = 1, message = "用户ID必须大于0") Long id) {
        return ApiResponse.success(userQueryApplicationService.getUserById(id));
    }

    /**
     * 根据姓名模糊 + 分页条件查询用户列表。
     */
    @GetMapping
    public ApiResponse<PageResult<UserVO>> queryUsers(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1")
            @Min(value = 1, message = "页号必须大于0") Integer pageNo,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10")
            @Min(value = 1, message = "每页数量必须大于0") Integer pageSize) {
        UserQueryDTO query = new UserQueryDTO();
        query.setName(name);
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        return ApiResponse.success(userQueryApplicationService.queryUsers(query));
    }
}

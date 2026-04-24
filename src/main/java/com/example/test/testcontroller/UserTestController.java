package com.example.test.testcontroller;

import com.example.test.application.UserQueryApplicationService;
import com.example.test.application.dto.UserQueryDTO;
import com.example.test.common.model.ApiResponse;
import com.example.test.common.model.PageResult;
import com.example.test.controller.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 独立测试入口：仅用于接口测试与联调验证，禁止侵入业务实现。
 * 生产环境如无需暴露可通过配置或 Profile 关闭此包扫描。
 */
@Slf4j
@RestController
@RequestMapping("/test/users")
@RequiredArgsConstructor
public class UserTestController {

    private final UserQueryApplicationService userQueryApplicationService;

    @GetMapping("/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.success("pong");
    }

    @GetMapping("/{id}")
    public ApiResponse<UserVO> getById(@PathVariable("id") Long id) {
        return ApiResponse.success(userQueryApplicationService.getUserById(id));
    }

    @GetMapping
    public ApiResponse<PageResult<UserVO>> list(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        UserQueryDTO query = new UserQueryDTO();
        query.setName(name);
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        return ApiResponse.success(userQueryApplicationService.queryUsers(query));
    }
}

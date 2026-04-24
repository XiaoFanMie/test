package com.example.test.application;

import com.example.test.application.dto.UserQueryDTO;
import com.example.test.common.model.PageResult;
import com.example.test.controller.vo.UserVO;

/**
 * 用户查询应用服务接口：对外暴露查询用例入口，不承载业务规则。
 */
public interface UserQueryApplicationService {

    UserVO getUserById(Long id);

    PageResult<UserVO> queryUsers(UserQueryDTO query);
}

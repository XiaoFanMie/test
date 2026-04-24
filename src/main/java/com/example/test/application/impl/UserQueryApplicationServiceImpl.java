package com.example.test.application.impl;

import com.example.test.application.UserQueryApplicationService;
import com.example.test.application.dto.UserQueryDTO;
import com.example.test.common.model.PageResult;
import com.example.test.controller.vo.UserVO;
import com.example.test.convert.UserConvert;
import com.example.test.domain.model.UserDO;
import com.example.test.domain.service.UserDomainQueryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户查询应用服务实现：负责用例编排与 VO 组装，业务规则委托领域层。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserQueryApplicationServiceImpl implements UserQueryApplicationService {

    private final UserDomainQueryService userDomainQueryService;

    @Override
    public UserVO getUserById(Long id) {
        UserDO userDO = userDomainQueryService.getUserById(id);
        return UserConvert.INSTANCE.toVO(userDO);
    }

    @Override
    public PageResult<UserVO> queryUsers(UserQueryDTO query) {
        PageResult<UserDO> page = userDomainQueryService.queryUsers(query);
        List<UserVO> records = UserConvert.INSTANCE.toVOList(page.getRecords());
        return PageResult.of(page.getTotal(), page.getPageNo(), page.getPageSize(), records);
    }
}

package com.example.test.domain.service;

import com.example.test.application.dto.UserQueryDTO;
import com.example.test.common.exception.BusinessException;
import com.example.test.common.exception.ErrorCode;
import com.example.test.common.model.PageResult;
import com.example.test.domain.model.UserDO;
import com.example.test.infrastructure.mapper.UserMapper;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户查询领域服务：承载查询业务规则（分页边界、默认值、查询规则白名单）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDomainQueryService {

    /** 默认页号：业务规则要求最小从 1 开始。 */
    private static final int DEFAULT_PAGE_NO = 1;

    /** 默认每页数量，兼顾前端展示与数据库压力。 */
    private static final int DEFAULT_PAGE_SIZE = 10;

    /** 每页最大数量，避免单次查询压垮数据库。 */
    private static final int MAX_PAGE_SIZE = 100;

    private final UserMapper userMapper;

    /**
     * 根据主键查询用户，若不存在直接抛出业务异常。
     */
    public UserDO getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "用户ID非法");
        }
        UserDO userDO = userMapper.selectById(id);
        if (userDO == null) {
            throw new BusinessException(ErrorCode.DATA_NOT_FOUND, "用户不存在");
        }
        return userDO;
    }

    /**
     * 分页查询用户，执行参数修正与边界保护，空结果返回零条记录。
     */
    public PageResult<UserDO> queryUsers(UserQueryDTO query) {
        if (query == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "查询条件为空");
        }
        normalize(query);

        long total = userMapper.countByNameLike(query);
        if (total <= 0) {
            return PageResult.of(0L, query.getPageNo(), query.getPageSize(), Collections.emptyList());
        }
        List<UserDO> records = userMapper.selectByNameLikeWithPage(query);
        return PageResult.of(total, query.getPageNo(), query.getPageSize(), records);
    }

    /**
     * 统一修正分页参数并回填 offset，避免持久层处理业务规则。
     */
    private void normalize(UserQueryDTO query) {
        int pageNo = query.getPageNo() == null || query.getPageNo() < 1 ? DEFAULT_PAGE_NO : query.getPageNo();
        int pageSize;
        if (query.getPageSize() == null || query.getPageSize() < 1) {
            pageSize = DEFAULT_PAGE_SIZE;
        } else {
            pageSize = Math.min(query.getPageSize(), MAX_PAGE_SIZE);
        }
        if (query.getName() != null) {
            query.setName(query.getName().trim());
        }
        query.setPageNo(pageNo);
        query.setPageSize(pageSize);
        query.setOffset((pageNo - 1) * pageSize);
    }
}

package com.example.test.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.test.application.dto.UserQueryDTO;
import com.example.test.common.exception.BusinessException;
import com.example.test.common.exception.ErrorCode;
import com.example.test.common.model.PageResult;
import com.example.test.domain.model.UserDO;
import com.example.test.infrastructure.mapper.UserMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 用户查询领域服务单元测试：覆盖参数校验、边界、异常与分页规则。
 */
@ExtendWith(MockitoExtension.class)
class UserDomainQueryServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserDomainQueryService userDomainQueryService;

    @Test
    @DisplayName("ID 为空抛出参数异常")
    void getUserById_nullId_throwsParamException() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userDomainQueryService.getUserById(null));
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("ID 非正抛出参数异常")
    void getUserById_negativeId_throwsParamException() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userDomainQueryService.getUserById(0L));
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("ID 不存在抛出数据不存在异常")
    void getUserById_notFound_throwsBusiness() {
        when(userMapper.selectById(anyLong())).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userDomainQueryService.getUserById(99L));
        assertEquals(ErrorCode.DATA_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("ID 查询成功返回用户")
    void getUserById_found_returnsUser() {
        UserDO userDO = new UserDO();
        userDO.setId(1L);
        userDO.setName("张三");
        when(userMapper.selectById(1L)).thenReturn(userDO);
        UserDO result = userDomainQueryService.getUserById(1L);
        assertEquals("张三", result.getName());
    }

    @Test
    @DisplayName("查询条件为 null 抛出参数异常")
    void queryUsers_nullQuery_throwsParamException() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> userDomainQueryService.queryUsers(null));
        assertEquals(ErrorCode.PARAM_INVALID.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("分页参数非法时应被领域层修正为默认值")
    void queryUsers_invalidPagination_normalized() {
        UserQueryDTO query = new UserQueryDTO();
        query.setPageNo(-5);
        query.setPageSize(0);
        when(userMapper.countByNameLike(any())).thenReturn(3L);
        when(userMapper.selectByNameLikeWithPage(any())).thenReturn(Collections.emptyList());

        userDomainQueryService.queryUsers(query);

        ArgumentCaptor<UserQueryDTO> captor = ArgumentCaptor.forClass(UserQueryDTO.class);
        verify(userMapper, times(1)).selectByNameLikeWithPage(captor.capture());
        UserQueryDTO used = captor.getValue();
        assertEquals(1, used.getPageNo());
        assertEquals(10, used.getPageSize());
        assertEquals(0, used.getOffset());
    }

    @Test
    @DisplayName("pageSize 超过上限应被截断到最大值")
    void queryUsers_oversizePageSize_cappedToMax() {
        UserQueryDTO query = new UserQueryDTO();
        query.setPageNo(2);
        query.setPageSize(9999);
        when(userMapper.countByNameLike(any())).thenReturn(500L);
        when(userMapper.selectByNameLikeWithPage(any())).thenReturn(new ArrayList<>());

        userDomainQueryService.queryUsers(query);

        ArgumentCaptor<UserQueryDTO> captor = ArgumentCaptor.forClass(UserQueryDTO.class);
        verify(userMapper).selectByNameLikeWithPage(captor.capture());
        UserQueryDTO used = captor.getValue();
        assertEquals(100, used.getPageSize());
        assertEquals(100, used.getOffset());
    }

    @Test
    @DisplayName("总数为 0 时返回空结果且跳过列表查询")
    void queryUsers_zeroTotal_skipsListQuery() {
        UserQueryDTO query = new UserQueryDTO();
        query.setName("none");
        when(userMapper.countByNameLike(any())).thenReturn(0L);

        PageResult<UserDO> page = userDomainQueryService.queryUsers(query);

        assertEquals(0L, page.getTotal());
        assertTrue(page.getRecords().isEmpty());
        verify(userMapper, times(0)).selectByNameLikeWithPage(any());
    }

    @Test
    @DisplayName("正常查询返回总数与记录")
    void queryUsers_normal_returnsPage() {
        UserQueryDTO query = new UserQueryDTO();
        query.setName("张");
        query.setPageNo(1);
        query.setPageSize(10);
        UserDO userDO = new UserDO();
        userDO.setId(1L);
        userDO.setName("张三");
        List<UserDO> list = Collections.singletonList(userDO);
        when(userMapper.countByNameLike(any())).thenReturn(1L);
        when(userMapper.selectByNameLikeWithPage(any())).thenReturn(list);

        PageResult<UserDO> page = userDomainQueryService.queryUsers(query);

        assertEquals(1L, page.getTotal());
        assertEquals(1, page.getRecords().size());
        assertEquals("张三", page.getRecords().get(0).getName());
    }
}

package com.example.test.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.example.test.application.dto.UserQueryDTO;
import com.example.test.application.impl.UserQueryApplicationServiceImpl;
import com.example.test.common.model.PageResult;
import com.example.test.controller.vo.UserVO;
import com.example.test.domain.model.UserDO;
import com.example.test.domain.service.UserDomainQueryService;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 用户查询应用服务单元测试：验证与领域层协作及 VO 转换结果。
 */
@ExtendWith(MockitoExtension.class)
class UserQueryApplicationServiceImplTest {

    @Mock
    private UserDomainQueryService userDomainQueryService;

    @InjectMocks
    private UserQueryApplicationServiceImpl userQueryApplicationService;

    @Test
    @DisplayName("按 ID 查询应委托领域层并返回 VO")
    void getUserById_delegateAndConvert() {
        UserDO userDO = new UserDO();
        userDO.setId(1L);
        userDO.setName("张三");
        when(userDomainQueryService.getUserById(eq(1L))).thenReturn(userDO);

        UserVO vo = userQueryApplicationService.getUserById(1L);
        assertEquals(1L, vo.getId());
        assertEquals("张三", vo.getName());
    }

    @Test
    @DisplayName("分页查询应将领域分页结果转换为 VO 分页")
    void queryUsers_delegateAndConvertPage() {
        UserDO userDO = new UserDO();
        userDO.setId(2L);
        userDO.setName("李四");
        PageResult<UserDO> domainPage = PageResult.of(1L, 1, 10, Collections.singletonList(userDO));
        when(userDomainQueryService.queryUsers(any(UserQueryDTO.class))).thenReturn(domainPage);

        UserQueryDTO query = new UserQueryDTO();
        query.setName("李");
        PageResult<UserVO> page = userQueryApplicationService.queryUsers(query);

        assertEquals(1L, page.getTotal());
        assertEquals(1, page.getPageNo());
        assertEquals(10, page.getPageSize());
        assertEquals(1, page.getRecords().size());
        assertEquals("李四", page.getRecords().get(0).getName());
    }
}

package com.example.test.infrastructure.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.test.application.dto.UserQueryDTO;
import com.example.test.domain.model.UserDO;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * UserMapper integration test: verifies SQL and pagination behavior against H2.
 */
@SpringBootTest
class UserMapperIntegrationTest {

    private static final String NAME_ZHANGSAN = "\u5f20\u4e09";
    private static final String NAME_PREFIX_ZHANG = "\u5f20";

    @Autowired
    private UserMapper userMapper;

    @Test
    @DisplayName("selectById returns existing record")
    void selectById_existing() {
        UserDO user = userMapper.selectById(1L);
        assertNotNull(user);
        assertEquals(NAME_ZHANGSAN, user.getName());
    }

    @Test
    @DisplayName("selectById returns null when not found")
    void selectById_notExisting_returnsNull() {
        assertNull(userMapper.selectById(9999L));
    }

    @Test
    @DisplayName("countByNameLike matches prefix")
    void countByNameLike_matches() {
        UserQueryDTO query = new UserQueryDTO();
        query.setName(NAME_PREFIX_ZHANG);
        long count = userMapper.countByNameLike(query);
        assertTrue(count >= 2);
    }

    @Test
    @DisplayName("selectByNameLikeWithPage returns paged result")
    void selectByNameLikeWithPage_paged() {
        UserQueryDTO query = new UserQueryDTO();
        query.setName(NAME_PREFIX_ZHANG);
        query.setPageNo(1);
        query.setPageSize(1);
        query.setOffset(0);
        List<UserDO> list = userMapper.selectByNameLikeWithPage(query);
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("selectByNameLikeWithPage returns all when name empty")
    void selectByNameLikeWithPage_emptyName() {
        UserQueryDTO query = new UserQueryDTO();
        query.setPageNo(1);
        query.setPageSize(10);
        query.setOffset(0);
        List<UserDO> list = userMapper.selectByNameLikeWithPage(query);
        assertTrue(list.size() >= 5);
    }
}

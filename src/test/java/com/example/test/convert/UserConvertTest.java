package com.example.test.convert;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.example.test.controller.vo.UserVO;
import com.example.test.domain.model.UserDO;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * UserConvert 转换器单元测试：覆盖空值、正常值与集合转换。
 */
class UserConvertTest {

    @Test
    @DisplayName("DO 为 null 时转换结果应为 null")
    void toVO_null_returnsNull() {
        assertNull(UserConvert.INSTANCE.toVO(null));
    }

    @Test
    @DisplayName("DO 转 VO 正常字段一致")
    void toVO_normal_fieldsMapped() {
        UserDO userDO = new UserDO();
        userDO.setId(1L);
        userDO.setName("张三");
        userDO.setPhone("13800000001");
        userDO.setEmail("zhangsan@example.com");
        userDO.setCreateTime(LocalDateTime.of(2024, 1, 1, 10, 0));

        UserVO vo = UserConvert.INSTANCE.toVO(userDO);
        assertNotNull(vo);
        assertEquals(userDO.getId(), vo.getId());
        assertEquals(userDO.getName(), vo.getName());
        assertEquals(userDO.getPhone(), vo.getPhone());
        assertEquals(userDO.getEmail(), vo.getEmail());
        assertEquals(userDO.getCreateTime(), vo.getCreateTime());
    }

    @Test
    @DisplayName("列表转换保持元素数量与顺序")
    void toVOList_normal_sizeAndOrder() {
        UserDO a = new UserDO();
        a.setId(1L);
        a.setName("A");
        UserDO b = new UserDO();
        b.setId(2L);
        b.setName("B");

        List<UserVO> vos = UserConvert.INSTANCE.toVOList(Arrays.asList(a, b));
        assertEquals(2, vos.size());
        assertEquals(1L, vos.get(0).getId());
        assertEquals(2L, vos.get(1).getId());
    }
}

package com.example.test.infrastructure.mapper;

import com.example.test.application.dto.UserQueryDTO;
import com.example.test.domain.model.UserDO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问层：仅承载 SQL 与结果映射，不包含业务规则。
 */
@Mapper
public interface UserMapper {

    UserDO selectById(@Param("id") Long id);

    List<UserDO> selectByNameLikeWithPage(@Param("query") UserQueryDTO query);

    long countByNameLike(@Param("query") UserQueryDTO query);
}

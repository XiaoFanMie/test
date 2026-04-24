package com.example.test.convert;

import com.example.test.controller.vo.UserVO;
import com.example.test.domain.model.UserDO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 用户对象转换器：统一 DO -> VO 的字段映射，禁止业务代码手工 set。
 */
@Mapper
public interface UserConvert {

    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    UserVO toVO(UserDO userDO);

    List<UserVO> toVOList(List<UserDO> userDOList);
}

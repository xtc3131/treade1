package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.UserAuth;

/**
 * 用户认证Mapper接口
 */
@Mapper
public interface UserAuthMapper extends BaseMapper<UserAuth> {
}

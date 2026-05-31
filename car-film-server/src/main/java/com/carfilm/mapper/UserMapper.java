package com.carfilm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.carfilm.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}

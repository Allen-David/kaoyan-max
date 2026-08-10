package com.situ.kaoyanmax.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.situ.kaoyanmax.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}

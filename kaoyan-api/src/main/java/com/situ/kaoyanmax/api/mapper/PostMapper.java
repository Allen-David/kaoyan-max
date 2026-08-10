package com.situ.kaoyanmax.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.situ.kaoyanmax.model.entity.Post;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
}

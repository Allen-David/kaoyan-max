package com.situ.kaoyanmax.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.situ.kaoyanmax.model.entity.ExamQuestion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 试卷-题目关联 Mapper
 */
@Mapper
public interface ExamQuestionMapper extends BaseMapper<ExamQuestion> {
}

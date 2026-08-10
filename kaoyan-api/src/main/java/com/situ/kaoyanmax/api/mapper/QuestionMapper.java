package com.situ.kaoyanmax.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.situ.kaoyanmax.model.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 随机抽取题目
     */
    List<Question> selectRandom(@Param("subjectId") Long subjectId,
                                @Param("chapterId") Long chapterId,
                                @Param("n") int n);

    /**
     * 按科目统计某用户的答题正确率
     */
    List<Map<String, Object>> selectSubjectStats(@Param("userId") Long userId);
}

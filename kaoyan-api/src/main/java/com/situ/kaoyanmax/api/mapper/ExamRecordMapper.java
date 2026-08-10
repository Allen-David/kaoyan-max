package com.situ.kaoyanmax.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.situ.kaoyanmax.model.entity.ExamRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考试记录 Mapper
 */
@Mapper
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {
}

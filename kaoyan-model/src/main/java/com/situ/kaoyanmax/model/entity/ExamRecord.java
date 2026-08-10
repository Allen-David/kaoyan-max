package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 考试记录表（一次考试作答）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_exam_record")
public class ExamRecord extends BaseEntity {

    private Long paperId;
    private Long userId;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    /** 状态 0=进行中 1=已交卷 2=已评分 */
    private Integer status;
    /** 得分 */
    private Integer score;
}

package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 试卷表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_exam_paper")
public class ExamPaper extends BaseEntity {

    private String title;
    /** 科目 id */
    private Long subjectId;
    /** 总分 */
    private Integer totalScore;
    /** 及格分 */
    private Integer passScore;
    /** 考试时长（分钟） */
    private Integer durationMin;
    /** 组卷方式 1=手动 2=随机 */
    private Integer type;
    /** 状态 0=未发布 1=已发布 */
    private Integer status;
}

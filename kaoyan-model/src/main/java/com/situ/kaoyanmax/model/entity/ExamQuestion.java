package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 试卷-题目关联表
 */
@Data
@TableName("tb_exam_question")
public class ExamQuestion implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long paperId;
    private Long questionId;
    /** 该题分值 */
    private Integer score;
    private Integer sortNo;
}

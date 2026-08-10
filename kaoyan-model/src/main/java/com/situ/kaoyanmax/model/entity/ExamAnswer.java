package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 考试作答明细表
 */
@Data
@TableName("tb_exam_answer")
public class ExamAnswer implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private Long questionId;
    private String userAnswer;
    /** 0=错 1=对（主观题可空） */
    private Integer isCorrect;
    /** 该题得分 */
    private Integer score;
}

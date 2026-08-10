package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 答题记录表
 */
@Data
@TableName("tb_answer_record")
public class AnswerRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long questionId;
    /** 用户作答（选项 id 集合 / 判断值 / 简答文本） */
    private String userAnswer;
    /** 0=错 1=对（简答题可空） */
    private Integer isCorrect;
    private LocalDateTime answerTime;
    private LocalDateTime createTime;
}

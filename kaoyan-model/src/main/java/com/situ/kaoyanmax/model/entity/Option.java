package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 题目选项表
 */
@Data
@TableName("tb_option")
public class Option implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属题目 id */
    private Long questionId;
    /** 选项内容 */
    private String content;
    /** 0=错误 1=正确 */
    private Integer isCorrect;
    /** 选项顺序 0=A 1=B 2=C 3=D */
    private Integer sortNo;
}

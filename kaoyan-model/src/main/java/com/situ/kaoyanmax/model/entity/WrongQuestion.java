package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 错题本表
 */
@Data
@TableName("tb_wrong_question")
public class WrongQuestion implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long questionId;
    /** 累计答错次数 */
    private Integer wrongCount;
    private LocalDateTime lastWrongTime;
    /** 0=在错题本 1=已掌握移除 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

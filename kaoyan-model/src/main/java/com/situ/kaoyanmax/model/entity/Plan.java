package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 学习计划表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_plan")
public class Plan extends BaseEntity {

    private Long userId;
    private String title;
    private Long subjectId;
    private String target;
    private LocalDate startDate;
    private LocalDate endDate;
    /** 状态 0=进行中 1=已完成 2=已放弃 */
    private Integer status;
}

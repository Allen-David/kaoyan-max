package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 计划每日任务表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_plan_task")
public class PlanTask extends BaseEntity {

    private Long planId;
    private String title;
    private LocalDate taskDate;
    /** 预计学习时长（分钟） */
    private Integer duration;
    /** 0=未完成 1=已完成 */
    private Integer done;
}

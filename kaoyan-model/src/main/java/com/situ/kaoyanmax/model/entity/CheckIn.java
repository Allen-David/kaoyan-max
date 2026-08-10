package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 每日打卡表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_check_in")
public class CheckIn extends BaseEntity {

    private Long userId;
    private Long planId;
    private LocalDate checkDate;
    /** 学习时长（分钟） */
    private Integer studyDuration;
    private String memo;
}

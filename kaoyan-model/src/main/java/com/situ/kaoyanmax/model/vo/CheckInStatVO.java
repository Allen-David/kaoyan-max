package com.situ.kaoyanmax.model.vo;

import lombok.Data;

@Data
public class CheckInStatVO {

    /** 累计打卡天数 */
    private Long totalDays;
    /** 连续打卡天数 */
    private Long continuousDays;
    /** 累计学习时长（分钟） */
    private Long totalDuration;
    /** 今日是否已打卡 */
    private Boolean todayChecked;
}

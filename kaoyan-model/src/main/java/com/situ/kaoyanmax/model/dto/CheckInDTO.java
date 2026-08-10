package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckInDTO {

    @NotNull(message = "计划 id 不能为空")
    private Long planId;
    /** 学习时长（分钟） */
    private Integer studyDuration;
    private String memo;
}

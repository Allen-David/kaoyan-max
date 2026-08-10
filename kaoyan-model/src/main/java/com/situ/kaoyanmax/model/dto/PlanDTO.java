package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PlanDTO {

    @NotBlank(message = "计划标题不能为空")
    private String title;
    @NotNull(message = "科目不能为空")
    private Long subjectId;
    private String target;
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
}

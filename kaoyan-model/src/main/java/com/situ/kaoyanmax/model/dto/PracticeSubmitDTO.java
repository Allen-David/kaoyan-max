package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PracticeSubmitDTO {

    @NotNull(message = "题目 id 不能为空")
    private Long questionId;

    @NotBlank(message = "答案不能为空")
    private String userAnswer;
}

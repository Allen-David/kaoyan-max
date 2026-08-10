package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OptionDTO {

    @NotBlank(message = "选项内容不能为空")
    private String content;
    @NotNull(message = "是否正确不能为空")
    private Integer isCorrect;
    private Integer sortNo;
}

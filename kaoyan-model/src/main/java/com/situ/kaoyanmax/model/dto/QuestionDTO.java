package com.situ.kaoyanmax.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuestionDTO {

    @NotNull(message = "科目不能为空")
    private Long subjectId;
    private Long chapterId;
    @NotNull(message = "题型不能为空")
    private Integer type;
    private Integer difficulty;
    @NotBlank(message = "题干不能为空")
    private String content;
    private String analysis;
    /** 判断题/简答题参考答案 */
    private String answer;
    private Integer year;
    @Valid
    private List<OptionDTO> options;
}

package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SubmitExamDTO {

    @NotNull(message = "考试记录 id 不能为空")
    private Long recordId;

    private List<AnswerDTO> answers;

    @Data
    public static class AnswerDTO {
        @NotNull
        private Long questionId;
        private String userAnswer;
    }
}

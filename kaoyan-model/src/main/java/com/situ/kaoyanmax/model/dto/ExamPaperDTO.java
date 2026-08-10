package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ExamPaperDTO {

    @NotBlank(message = "试卷标题不能为空")
    private String title;
    @NotNull(message = "科目不能为空")
    private Long subjectId;
    private Integer totalScore;
    private Integer passScore;
    @NotNull(message = "考试时长不能为空")
    private Integer durationMin;
    /** 组卷方式 1=手动 2=随机 */
    private Integer type;
    /** 手动组卷时的题目 id 与分值 */
    private List<PaperQuestionDTO> questions;

    @Data
    public static class PaperQuestionDTO {
        @NotNull
        private Long questionId;
        @NotNull
        private Integer score;
    }
}

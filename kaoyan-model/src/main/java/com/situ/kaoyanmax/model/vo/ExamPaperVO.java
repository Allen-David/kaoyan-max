package com.situ.kaoyanmax.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExamPaperVO {

    private Long id;
    private String title;
    private Long subjectId;
    private Integer totalScore;
    private Integer passScore;
    private Integer durationMin;
    private List<QuestionVO> questions;
    private LocalDateTime createTime;
}

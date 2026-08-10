package com.situ.kaoyanmax.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class QuestionVO {

    private Long id;
    private Long subjectId;
    private Long chapterId;
    private Integer type;
    private Integer difficulty;
    private String content;
    private String analysis;
    private String answer;
    private Integer year;
    private List<OptionVO> options;
    /** 收藏数等扩展字段 */
    private Integer favoriteCount;
}

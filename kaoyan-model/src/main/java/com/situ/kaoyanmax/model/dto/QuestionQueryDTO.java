package com.situ.kaoyanmax.model.dto;

import com.situ.kaoyanmax.common.base.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class QuestionQueryDTO extends PageQuery {

    private Long subjectId;
    private Long chapterId;
    private Integer type;
    private Integer difficulty;
    private String keyword;
    private Integer year;
}

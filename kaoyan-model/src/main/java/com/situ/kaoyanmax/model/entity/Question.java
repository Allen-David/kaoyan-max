package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 题目表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_question")
public class Question extends BaseEntity {

    /** 科目 id */
    private Long subjectId;
    /** 章节 id（可空，表示综合题） */
    private Long chapterId;
    /** 题型 1=单选 2=多选 3=判断 4=简答 */
    private Integer type;
    /** 难度 1~5 */
    private Integer difficulty;
    /** 题干 */
    private String content;
    /** 解析 */
    private String analysis;
    /** 判断题存 true/false；简答题存参考答案 */
    private String answer;
    /** 年份标签 */
    private Integer year;
}

package com.situ.kaoyanmax.model.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PracticeStatsVO {

    /** 累计答题数 */
    private Long totalCount;
    /** 正确数 */
    private Long correctCount;
    /** 正确率 */
    private Double correctRate;
    /** 错题本数量 */
    private Long wrongCount;
    /** 按科目正确率：subjectId -> {total, correct, rate} */
    private List<Map<String, Object>> subjectStats;
}

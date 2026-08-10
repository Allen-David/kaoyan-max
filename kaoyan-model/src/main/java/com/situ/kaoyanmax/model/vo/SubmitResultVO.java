package com.situ.kaoyanmax.model.vo;

import lombok.Data;

@Data
public class SubmitResultVO {

    /** 是否正确（简答题为 null，待自评） */
    private Boolean correct;
    /** 正确答案 */
    private String correctAnswer;
    /** 解析 */
    private String analysis;
}

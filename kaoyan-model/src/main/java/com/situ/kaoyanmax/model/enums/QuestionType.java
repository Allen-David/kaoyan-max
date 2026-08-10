package com.situ.kaoyanmax.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 题目类型
 */
@Getter
@AllArgsConstructor
public enum QuestionType {

    SINGLE(1, "单选"),
    MULTI(2, "多选"),
    JUDGE(3, "判断"),
    SHORT_ANSWER(4, "简答");

    private final int code;
    private final String desc;

    public static QuestionType of(Integer code) {
        if (code == null) {
            return null;
        }
        for (QuestionType t : values()) {
            if (t.code == code) {
                return t;
            }
        }
        return null;
    }
}

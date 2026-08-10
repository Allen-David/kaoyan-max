package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 历年分数线表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_score_line")
public class ScoreLine extends BaseEntity {

    private Long schoolId;
    private Long majorId;
    private Integer year;
    /** 分数线分数 */
    private Integer score;
    /** 考试科目（政治/英语/数学/专业课） */
    private String subject;
    /** 录取人数 */
    private Integer total;
}

package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 科目表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_subject")
public class Subject extends BaseEntity {

    /** 科目名（政治/英语一/数学一…） */
    private String name;
    /** 科目编码 */
    private String code;
    /** 排序号 */
    private Integer sortNo;
}

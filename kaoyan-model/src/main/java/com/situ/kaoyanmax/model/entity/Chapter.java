package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 章节表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_chapter")
public class Chapter extends BaseEntity {

    /** 所属科目 id */
    private Long subjectId;
    /** 章节名 */
    private String name;
    /** 排序号 */
    private Integer sortNo;
}

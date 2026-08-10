package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资料评论表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_material_comment")
public class MaterialComment extends BaseEntity {

    private Long materialId;
    private Long userId;
    private String content;
    /** 评分 1~5 */
    private Integer rating;
}

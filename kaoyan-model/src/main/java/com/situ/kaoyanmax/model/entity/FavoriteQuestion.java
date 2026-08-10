package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 题目收藏表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_favorite_question")
public class FavoriteQuestion extends BaseEntity {

    private Long userId;
    private Long questionId;
}

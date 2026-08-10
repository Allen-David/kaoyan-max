package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子收藏表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_post_favorite")
public class PostFavorite extends BaseEntity {

    private Long userId;
    private Long postId;
}

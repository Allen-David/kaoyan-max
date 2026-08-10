package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帖子评论表（支持回复，parentId 自引用）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_comment")
public class Comment extends BaseEntity {

    private Long postId;
    private Long userId;
    /** 父评论 id，0=一级评论 */
    private Long parentId;
    private String content;
    private Integer likeCount;
}

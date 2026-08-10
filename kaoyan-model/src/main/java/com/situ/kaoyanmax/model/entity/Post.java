package com.situ.kaoyanmax.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.situ.kaoyanmax.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 社区帖子表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_post")
public class Post extends BaseEntity {

    private Long userId;
    private String title;
    /** 正文（Markdown/富文本） */
    private String content;
    /** 标签，逗号分隔 */
    private String tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer favoriteCount;
    /** 状态 0=正常 1=锁定 2=隐藏 */
    private Integer status;
    /** 是否置顶 0=否 1=是 */
    private Integer top;
}

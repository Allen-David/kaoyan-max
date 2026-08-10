package com.situ.kaoyanmax.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentDTO {

    @NotNull(message = "帖子 id 不能为空")
    private Long postId;
    /** 父评论 id，0=一级评论 */
    private Long parentId;
    @NotBlank(message = "评论内容不能为空")
    private String content;
}

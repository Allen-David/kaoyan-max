package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.model.dto.CommentDTO;
import com.situ.kaoyanmax.model.entity.Comment;

import java.util.List;

/**
 * 经验交流社区 - 评论服务
 */
public interface CommentService extends IService<Comment> {

    /**
     * 查询帖子评论列表（按 parentId、createTime 升序）
     */
    List<Comment> list(Long postId);

    /**
     * 发表评论（事务，Post.commentCount + 1）
     */
    Long create(CommentDTO dto);
}

package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.CommentMapper;
import com.situ.kaoyanmax.api.mapper.PostMapper;
import com.situ.kaoyanmax.api.service.CommentService;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.CommentDTO;
import com.situ.kaoyanmax.model.entity.Comment;
import com.situ.kaoyanmax.model.entity.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final PostMapper postMapper;

    @Override
    public List<Comment> list(Long postId) {
        return list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .orderByAsc(Comment::getParentId)
                .orderByAsc(Comment::getCreateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CommentDTO dto) {
        Post post = postMapper.selectById(dto.getPostId());
        if (post == null) {
            throw new BizException(ResultCode.POST_NOT_EXIST);
        }
        Comment comment = new Comment();
        BeanUtil.copyProperties(dto, comment);
        comment.setUserId(UserContext.getUserId());
        comment.setLikeCount(0);
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        save(comment);
        post.setCommentCount(post.getCommentCount() == null ? 0 : post.getCommentCount() + 1);
        postMapper.updateById(post);
        return comment.getId();
    }
}

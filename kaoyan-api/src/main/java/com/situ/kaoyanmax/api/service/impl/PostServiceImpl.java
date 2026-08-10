package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.CommentMapper;
import com.situ.kaoyanmax.api.mapper.PostFavoriteMapper;
import com.situ.kaoyanmax.api.mapper.PostLikeMapper;
import com.situ.kaoyanmax.api.mapper.PostMapper;
import com.situ.kaoyanmax.api.service.PostService;
import com.situ.kaoyanmax.api.service.UserService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.PostDTO;
import com.situ.kaoyanmax.model.entity.Comment;
import com.situ.kaoyanmax.model.entity.Post;
import com.situ.kaoyanmax.model.entity.PostFavorite;
import com.situ.kaoyanmax.model.entity.PostLike;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.vo.PostVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final CommentMapper commentMapper;
    private final PostLikeMapper postLikeMapper;
    private final PostFavoriteMapper postFavoriteMapper;
    private final UserService userService;

    @Override
    public PageResult<PostVO> page(PageQuery query, String keyword) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 0)
                .like(StringUtils.hasText(keyword), Post::getTitle, keyword)
                .orderByDesc(Post::getTop)
                .orderByDesc(Post::getCreateTime);
        Page<Post> page = new Page<>(query.getPage(), query.getSize());
        IPage<Post> result = page(page, wrapper);
        List<Post> posts = result.getRecords();
        if (posts.isEmpty()) {
            return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), Collections.emptyList());
        }
        Long currentUserId = UserContext.getUserId();
        Set<Long> likedIds = currentUserId == null ? Collections.emptySet() : loadLikedIds(currentUserId, posts);
        Set<Long> favoritedIds = currentUserId == null ? Collections.emptySet() : loadFavoritedIds(currentUserId, posts);
        List<PostVO> records = posts.stream()
                .map(p -> toVO(p, likedIds, favoritedIds))
                .collect(Collectors.toList());
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public PostVO detail(Long id) {
        Post post = getById(id);
        if (post == null || post.getStatus() != 0) {
            throw new BizException(ResultCode.POST_NOT_EXIST);
        }
        post.setViewCount(safe(post.getViewCount()) + 1);
        updateById(post);
        Long currentUserId = UserContext.getUserId();
        Set<Long> likedIds = currentUserId == null ? Collections.emptySet() : loadLikedIds(currentUserId, List.of(post));
        Set<Long> favoritedIds = currentUserId == null ? Collections.emptySet() : loadFavoritedIds(currentUserId, List.of(post));
        return toVO(post, likedIds, favoritedIds);
    }

    @Override
    public Long create(PostDTO dto) {
        Post post = new Post();
        BeanUtil.copyProperties(dto, post);
        post.setUserId(UserContext.getUserId());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setFavoriteCount(0);
        post.setStatus(0);
        post.setTop(0);
        save(post);
        return post.getId();
    }

    @Override
    public void update(Long id, PostDTO dto) {
        Post exists = getById(id);
        if (exists == null) {
            throw new BizException(ResultCode.POST_NOT_EXIST);
        }
        if (!exists.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        Post post = new Post();
        BeanUtil.copyProperties(dto, post);
        post.setId(id);
        updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Post exists = getById(id);
        if (exists == null) {
            throw new BizException(ResultCode.POST_NOT_EXIST);
        }
        if (!exists.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getPostId, id));
        postLikeMapper.delete(new LambdaQueryWrapper<PostLike>().eq(PostLike::getPostId, id));
        postFavoriteMapper.delete(new LambdaQueryWrapper<PostFavorite>().eq(PostFavorite::getPostId, id));
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long id) {
        Post post = getById(id);
        if (post == null || post.getStatus() != 0) {
            throw new BizException(ResultCode.POST_NOT_EXIST);
        }
        Long userId = UserContext.getUserId();
        PostLike existing = postLikeMapper.selectOne(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getUserId, userId)
                .eq(PostLike::getPostId, id));
        if (existing != null) {
            postLikeMapper.deleteById(existing.getId());
            post.setLikeCount(safe(post.getLikeCount()) - 1);
        } else {
            PostLike like = new PostLike();
            like.setPostId(id);
            like.setUserId(userId);
            like.setCreateTime(LocalDateTime.now());
            postLikeMapper.insert(like);
            post.setLikeCount(safe(post.getLikeCount()) + 1);
        }
        updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favorite(Long id) {
        Post post = getById(id);
        if (post == null || post.getStatus() != 0) {
            throw new BizException(ResultCode.POST_NOT_EXIST);
        }
        Long userId = UserContext.getUserId();
        PostFavorite existing = postFavoriteMapper.selectOne(new LambdaQueryWrapper<PostFavorite>()
                .eq(PostFavorite::getUserId, userId)
                .eq(PostFavorite::getPostId, id));
        if (existing != null) {
            postFavoriteMapper.deleteById(existing.getId());
            post.setFavoriteCount(safe(post.getFavoriteCount()) - 1);
        } else {
            PostFavorite favorite = new PostFavorite();
            favorite.setPostId(id);
            favorite.setUserId(userId);
            postFavoriteMapper.insert(favorite);
            post.setFavoriteCount(safe(post.getFavoriteCount()) + 1);
        }
        updateById(post);
    }

    private Set<Long> loadLikedIds(Long userId, List<Post> posts) {
        List<Long> postIds = posts.stream().map(Post::getId).collect(Collectors.toList());
        List<PostLike> likes = postLikeMapper.selectList(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getUserId, userId)
                .in(PostLike::getPostId, postIds));
        return likes.stream().map(PostLike::getPostId).collect(Collectors.toSet());
    }

    private Set<Long> loadFavoritedIds(Long userId, List<Post> posts) {
        List<Long> postIds = posts.stream().map(Post::getId).collect(Collectors.toList());
        List<PostFavorite> favorites = postFavoriteMapper.selectList(new LambdaQueryWrapper<PostFavorite>()
                .eq(PostFavorite::getUserId, userId)
                .in(PostFavorite::getPostId, postIds));
        return favorites.stream().map(PostFavorite::getPostId).collect(Collectors.toSet());
    }

    private PostVO toVO(Post post, Set<Long> likedIds, Set<Long> favoritedIds) {
        PostVO vo = new PostVO();
        BeanUtil.copyProperties(post, vo);
        User user = userService.getById(post.getUserId());
        if (user != null) {
            vo.setUsername(StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername());
            vo.setUserAvatar(user.getAvatar());
        }
        vo.setLiked(likedIds.contains(post.getId()));
        vo.setFavorited(favoritedIds.contains(post.getId()));
        return vo;
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }
}

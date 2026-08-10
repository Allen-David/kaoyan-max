package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.dto.PostDTO;
import com.situ.kaoyanmax.model.entity.Post;
import com.situ.kaoyanmax.model.vo.PostVO;

/**
 * 经验交流社区 - 帖子服务
 */
public interface PostService extends IService<Post> {

    /**
     * 分页查询帖子（status=0，置顶优先、时间倒序）
     */
    PageResult<PostVO> page(PageQuery query, String keyword);

    /**
     * 帖子详情（校验存在且 status=0，浏览量 +1）
     */
    PostVO detail(Long id);

    /**
     * 发帖（当前用户，初始化计数字段）
     */
    Long create(PostDTO dto);

    /**
     * 修改帖子（校验作者归属）
     */
    void update(Long id, PostDTO dto);

    /**
     * 删除帖子（校验作者归属）
     */
    void delete(Long id);

    /**
     * 切换点赞（事务）
     */
    void like(Long id);

    /**
     * 切换收藏（事务）
     */
    void favorite(Long id);
}

package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.dto.MaterialDTO;
import com.situ.kaoyanmax.model.entity.Material;
import com.situ.kaoyanmax.model.vo.MaterialVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 资料分享服务
 */
public interface MaterialService extends IService<Material> {

    /**
     * 分页查询已审核资料
     */
    PageResult<MaterialVO> page(PageQuery query, String category, String keyword);

    /**
     * 资料详情
     */
    MaterialVO detail(Long id);

    /**
     * 上传资料，返回资料 id
     */
    Long upload(MaterialDTO dto, MultipartFile file);

    /**
     * 下载资料，返回文件访问 URL
     */
    String download(Long id);

    /**
     * 收藏资料（去重）
     */
    void favorite(Long id);

    /**
     * 取消收藏资料
     */
    void cancelFavorite(Long id);

    /**
     * 评价资料并重算评分
     */
    void comment(Long id, String content, Integer rating);

    /**
     * 我上传的资料
     */
    PageResult<Material> myUploads(PageQuery query);
}

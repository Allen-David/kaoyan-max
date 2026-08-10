package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.MaterialCommentMapper;
import com.situ.kaoyanmax.api.mapper.MaterialFavoriteMapper;
import com.situ.kaoyanmax.api.mapper.MaterialMapper;
import com.situ.kaoyanmax.api.service.FileService;
import com.situ.kaoyanmax.api.service.MaterialService;
import com.situ.kaoyanmax.api.service.UserService;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.MaterialDTO;
import com.situ.kaoyanmax.model.entity.Material;
import com.situ.kaoyanmax.model.entity.MaterialComment;
import com.situ.kaoyanmax.model.entity.MaterialFavorite;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.vo.MaterialVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {

    private final MaterialMapper materialMapper;
    private final MaterialFavoriteMapper materialFavoriteMapper;
    private final MaterialCommentMapper materialCommentMapper;
    private final FileService fileService;
    private final UserService userService;

    @Override
    public PageResult<MaterialVO> page(PageQuery query, String category, String keyword) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<Material>()
                .eq(Material::getStatus, 1)
                .eq(StringUtils.hasText(category), Material::getCategory, category)
                .like(StringUtils.hasText(keyword), Material::getTitle, keyword)
                .orderByDesc(Material::getCreateTime);
        Page<Material> page = new Page<>(query.getPage(), query.getSize());
        IPage<Material> result = page(page, wrapper);

        List<Material> materials = result.getRecords();
        if (materials.isEmpty()) {
            return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), Collections.emptyList());
        }
        Map<Long, String> usernameMap = loadUsernames(materials);
        Set<Long> favoritedIds = loadFavoritedIds(materials);
        List<MaterialVO> records = materials.stream()
                .map(m -> toVO(m, usernameMap.get(m.getUserId()), favoritedIds.contains(m.getId())))
                .collect(Collectors.toList());
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }

    @Override
    public MaterialVO detail(Long id) {
        Material material = getById(id);
        if (material == null) {
            throw new BizException(ResultCode.MATERIAL_NOT_EXIST);
        }
        String username = null;
        User user = userService.getById(material.getUserId());
        if (user != null) {
            username = user.getUsername();
        }
        return toVO(material, username, isFavorited(material.getId()));
    }

    @Override
    public Long upload(MaterialDTO dto, MultipartFile file) {
        String filePath = fileService.upload(file, "material");
        Material material = new Material();
        material.setTitle(dto.getTitle());
        material.setDescription(dto.getDescription());
        material.setCategory(dto.getCategory());
        material.setDownloadPoints(dto.getDownloadPoints());
        material.setFilePath(filePath);
        material.setFileName(file.getOriginalFilename());
        material.setFileSize(file.getSize());
        material.setFileType(StringUtils.getFilenameExtension(file.getOriginalFilename()));
        material.setDownloadCount(0);
        material.setScore(0);
        material.setStatus(0);
        material.setUserId(UserContext.getUserId());
        save(material);
        return material.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String download(Long id) {
        Material material = getById(id);
        if (material == null) {
            throw new BizException(ResultCode.MATERIAL_NOT_EXIST);
        }
        if (material.getStatus() == null || material.getStatus() != 1) {
            throw new BizException(ResultCode.MATERIAL_NOT_AUDITED);
        }
        Integer downloadPoints = material.getDownloadPoints();
        if (downloadPoints != null && downloadPoints > 0) {
            User user = userService.getById(UserContext.getUserId());
            if (user != null && !user.getId().equals(material.getUserId())) {
                int points = user.getPoints() == null ? 0 : user.getPoints();
                if (points < downloadPoints) {
                    throw new BizException(ResultCode.POINTS_NOT_ENOUGH);
                }
                user.setPoints(points - downloadPoints);
                userService.updateById(user);
            }
        }
        material.setDownloadCount((material.getDownloadCount() == null ? 0 : material.getDownloadCount()) + 1);
        updateById(material);
        return fileService.getAccessUrl(material.getFilePath());
    }

    @Override
    public void favorite(Long id) {
        Long userId = UserContext.getUserId();
        Long count = materialFavoriteMapper.selectCount(new LambdaQueryWrapper<MaterialFavorite>()
                .eq(MaterialFavorite::getUserId, userId)
                .eq(MaterialFavorite::getMaterialId, id));
        if (count != null && count > 0) {
            return;
        }
        MaterialFavorite favorite = new MaterialFavorite();
        favorite.setUserId(userId);
        favorite.setMaterialId(id);
        materialFavoriteMapper.insert(favorite);
    }

    @Override
    public void cancelFavorite(Long id) {
        Long userId = UserContext.getUserId();
        materialFavoriteMapper.delete(new LambdaQueryWrapper<MaterialFavorite>()
                .eq(MaterialFavorite::getUserId, userId)
                .eq(MaterialFavorite::getMaterialId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void comment(Long id, String content, Integer rating) {
        MaterialComment comment = new MaterialComment();
        comment.setMaterialId(id);
        comment.setUserId(UserContext.getUserId());
        comment.setContent(content);
        comment.setRating(rating);
        materialCommentMapper.insert(comment);

        // 重算评分：所有评论 rating 平均 * 10 取整
        List<MaterialComment> comments = materialCommentMapper.selectList(
                new LambdaQueryWrapper<MaterialComment>().eq(MaterialComment::getMaterialId, id));
        double avg = comments.stream()
                .filter(c -> c.getRating() != null)
                .mapToInt(MaterialComment::getRating)
                .average()
                .orElse(0.0);
        Material material = getById(id);
        if (material != null) {
            material.setScore((int) Math.round(avg * 10));
            updateById(material);
        }
    }

    @Override
    public PageResult<Material> myUploads(PageQuery query) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<Material>()
                .eq(Material::getUserId, userId)
                .orderByDesc(Material::getCreateTime);
        Page<Material> page = new Page<>(query.getPage(), query.getSize());
        IPage<Material> result = page(page, wrapper);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /** 转换为 VO，填充用户名与收藏标记 */
    private MaterialVO toVO(Material material, String username, boolean favorited) {
        MaterialVO vo = new MaterialVO();
        BeanUtil.copyProperties(material, vo);
        vo.setUsername(username);
        vo.setAvgScore(material.getScore() == null ? 0.0 : material.getScore() / 10.0);
        vo.setFavorited(favorited);
        return vo;
    }

    private boolean isFavorited(Long materialId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        Long count = materialFavoriteMapper.selectCount(new LambdaQueryWrapper<MaterialFavorite>()
                .eq(MaterialFavorite::getUserId, userId)
                .eq(MaterialFavorite::getMaterialId, materialId));
        return count != null && count > 0;
    }

    private Map<Long, String> loadUsernames(List<Material> materials) {
        Set<Long> userIds = materials.stream()
                .map(Material::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, String> map = new HashMap<>();
        for (User u : userService.listByIds(userIds)) {
            map.put(u.getId(), u.getUsername());
        }
        return map;
    }

    private Set<Long> loadFavoritedIds(List<Material> materials) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Collections.emptySet();
        }
        List<Long> materialIds = materials.stream().map(Material::getId).collect(Collectors.toList());
        List<MaterialFavorite> favorites = materialFavoriteMapper.selectList(
                new LambdaQueryWrapper<MaterialFavorite>()
                        .eq(MaterialFavorite::getUserId, userId)
                        .in(MaterialFavorite::getMaterialId, materialIds));
        return favorites.stream()
                .map(MaterialFavorite::getMaterialId)
                .collect(Collectors.toSet());
    }
}

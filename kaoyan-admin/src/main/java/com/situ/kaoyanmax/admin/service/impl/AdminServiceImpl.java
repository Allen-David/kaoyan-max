package com.situ.kaoyanmax.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.situ.kaoyanmax.admin.service.AdminService;
import com.situ.kaoyanmax.api.mapper.ExamPaperMapper;
import com.situ.kaoyanmax.api.mapper.MaterialMapper;
import com.situ.kaoyanmax.api.mapper.PostMapper;
import com.situ.kaoyanmax.api.mapper.QuestionMapper;
import com.situ.kaoyanmax.api.mapper.UserMapper;
import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.entity.ExamPaper;
import com.situ.kaoyanmax.model.entity.Material;
import com.situ.kaoyanmax.model.entity.Post;
import com.situ.kaoyanmax.model.entity.Question;
import com.situ.kaoyanmax.model.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserMapper userMapper;
    private final QuestionMapper questionMapper;
    private final PostMapper postMapper;
    private final MaterialMapper materialMapper;
    private final ExamPaperMapper examPaperMapper;

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(null));
        data.put("questionCount", questionMapper.selectCount(null));
        data.put("postCount", postMapper.selectCount(null));
        data.put("examPaperCount", examPaperMapper.selectCount(null));
        data.put("materialCount", materialMapper.selectCount(null));
        data.put("pendingMaterialCount", materialMapper.selectCount(
                new LambdaQueryWrapper<Material>().eq(Material::getStatus, 0)));
        return data;
    }

    @Override
    public PageResult<User> userPage(PageQuery query, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .like(StringUtils.hasText(keyword), User::getUsername, keyword)
                .or(StringUtils.hasText(keyword), w -> w.like(User::getNickname, keyword))
                .orderByDesc(User::getCreateTime);
        Page<User> page = new Page<>(query.getPage(), query.getSize());
        IPage<User> result = userMapper.selectPage(page, wrapper);
        // 列表不返回密码
        result.getRecords().forEach(u -> u.setPassword(null));
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    @Override
    public void setUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        User update = new User();
        update.setId(userId);
        update.setStatus(status);
        userMapper.updateById(update);
    }

    @Override
    public void auditMaterial(Long materialId, Integer status) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            throw new BizException(ResultCode.MATERIAL_NOT_EXIST);
        }
        Material update = new Material();
        update.setId(materialId);
        update.setStatus(status);
        materialMapper.updateById(update);
    }
}

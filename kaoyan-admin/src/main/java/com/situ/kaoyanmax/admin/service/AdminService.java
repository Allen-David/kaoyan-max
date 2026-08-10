package com.situ.kaoyanmax.admin.service;

import com.situ.kaoyanmax.common.base.PageQuery;
import com.situ.kaoyanmax.common.result.PageResult;
import com.situ.kaoyanmax.model.entity.User;

import java.util.Map;

/**
 * 后台管理服务：统计概览 / 用户管理 / 资料审核
 */
public interface AdminService {

    Map<String, Object> overview();

    PageResult<User> userPage(PageQuery query, String keyword);

    void setUserStatus(Long userId, Integer status);

    void auditMaterial(Long materialId, Integer status);
}

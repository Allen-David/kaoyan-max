package com.situ.kaoyanmax.api.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.situ.kaoyanmax.api.mapper.RoleMapper;
import com.situ.kaoyanmax.api.mapper.UserMapper;
import com.situ.kaoyanmax.api.mapper.UserRoleMapper;
import com.situ.kaoyanmax.common.constant.SecurityConstants;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.entity.Role;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.entity.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 用户认证信息加载：用户名 → 用户 + 角色（RBAC）
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        if (Integer.valueOf(1).equals(user.getStatus())) {
            throw new BizException(ResultCode.USER_DISABLED);
        }
        String roleCode = SecurityConstants.ROLE_STUDENT;
        UserRole userRole = userRoleMapper.selectOne(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, user.getId()));
        if (userRole != null) {
            Role role = roleMapper.selectById(userRole.getRoleId());
            if (role != null && role.getCode() != null) {
                roleCode = role.getCode();
            }
        }
        return new LoginUserDetails(user.getId(), user.getUsername(), user.getPassword(), roleCode);
    }
}

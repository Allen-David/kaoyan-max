package com.situ.kaoyanmax.api.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.situ.kaoyanmax.api.mapper.RoleMapper;
import com.situ.kaoyanmax.api.mapper.UserMapper;
import com.situ.kaoyanmax.api.mapper.UserRoleMapper;
import com.situ.kaoyanmax.api.security.JwtUtil;
import com.situ.kaoyanmax.api.security.LoginUserDetails;
import com.situ.kaoyanmax.api.security.UserDetailsServiceImpl;
import com.situ.kaoyanmax.api.service.UserService;
import com.situ.kaoyanmax.common.constant.SecurityConstants;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.model.dto.ChangePasswordDTO;
import com.situ.kaoyanmax.model.dto.LoginDTO;
import com.situ.kaoyanmax.model.dto.RegisterDTO;
import com.situ.kaoyanmax.model.dto.UpdateProfileDTO;
import com.situ.kaoyanmax.model.entity.Role;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.entity.UserRole;
import com.situ.kaoyanmax.model.vo.LoginVO;
import com.situ.kaoyanmax.model.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserDetailsServiceImpl userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        long exists = count(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (exists > 0) {
            throw new BizException(ResultCode.USER_ALREADY_EXIST);
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setGender(0);
        user.setStatus(0);
        user.setPoints(100);
        save(user);

        // 默认分配学生角色
        Role studentRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, SecurityConstants.ROLE_STUDENT));
        if (studentRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(studentRole.getId());
            userRoleMapper.insert(userRole);
        }
        return buildLoginVO(user, SecurityConstants.ROLE_STUDENT);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        LoginUserDetails details = (LoginUserDetails) userDetailsService.loadUserByUsername(dto.getUsername());
        if (!passwordEncoder.matches(dto.getPassword(), details.getPassword())) {
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }
        User user = getById(details.getUserId());
        return buildLoginVO(user, details.getRole());
    }

    @Override
    public UserVO getCurrentUser() {
        User user = getById(UserContext.getUserId());
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        return toVO(user);
    }

    @Override
    public void updateProfile(UpdateProfileDTO dto) {
        User user = new User();
        user.setId(UserContext.getUserId());
        BeanUtil.copyProperties(dto, user);
        updateById(user);
    }

    @Override
    public void changePassword(ChangePasswordDTO dto) {
        User user = getById(UserContext.getUserId());
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCode.OLD_PASSWORD_ERROR);
        }
        User update = new User();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        updateById(update);
    }

    @Override
    public void updateAvatar(String avatarUrl) {
        User update = new User();
        update.setId(UserContext.getUserId());
        update.setAvatar(avatarUrl);
        updateById(update);
    }

    @Override
    public UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }

    private LoginVO buildLoginVO(User user, String role) {
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), role);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(role);
        return vo;
    }
}

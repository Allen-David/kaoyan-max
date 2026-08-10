package com.situ.kaoyanmax.api.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.situ.kaoyanmax.model.dto.ChangePasswordDTO;
import com.situ.kaoyanmax.model.dto.LoginDTO;
import com.situ.kaoyanmax.model.dto.RegisterDTO;
import com.situ.kaoyanmax.model.dto.UpdateProfileDTO;
import com.situ.kaoyanmax.model.entity.User;
import com.situ.kaoyanmax.model.vo.LoginVO;
import com.situ.kaoyanmax.model.vo.UserVO;

/**
 * 用户服务
 */
public interface UserService extends IService<User> {

    LoginVO register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserVO getCurrentUser();

    void updateProfile(UpdateProfileDTO dto);

    void changePassword(ChangePasswordDTO dto);

    void updateAvatar(String avatarUrl);

    UserVO toVO(User user);
}

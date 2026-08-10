package com.situ.kaoyanmax.model.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    /** 角色，如 ROLE_STUDENT */
    private String role;
}

package com.situ.kaoyanmax.common.constant;

/**
 * 安全与鉴权相关常量
 */
public final class SecurityConstants {

    private SecurityConstants() {
    }

    /** Token 请求头 */
    public static final String AUTHORIZATION_HEADER = "Authorization";
    /** Token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";
    /** JWT 载荷中的用户 id 键 */
    public static final String CLAIM_USER_ID = "userId";
    /** JWT 载荷中的用户名键 */
    public static final String CLAIM_USERNAME = "username";

    /** 角色：学生 */
    public static final String ROLE_STUDENT = "ROLE_STUDENT";
    /** 角色：管理员 */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    /** 默认管理员账号 */
    public static final String DEFAULT_ADMIN_USERNAME = "admin";
    /** 默认管理员密码（BCrypt 明文） */
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";
}

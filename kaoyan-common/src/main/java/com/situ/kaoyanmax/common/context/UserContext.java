package com.situ.kaoyanmax.common.context;

/**
 * 当前登录用户上下文，基于 ThreadLocal，由 JWT 过滤器写入
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.userId();
    }

    public static String getUsername() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.username();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 登录用户信息
     *
     * @param userId   用户 id
     * @param username 用户名
     * @param role     角色（如 ROLE_STUDENT）
     */
    public record LoginUser(Long userId, String username, String role) {
    }
}

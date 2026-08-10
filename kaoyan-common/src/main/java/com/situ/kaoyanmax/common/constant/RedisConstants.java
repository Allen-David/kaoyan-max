package com.situ.kaoyanmax.common.constant;

/**
 * Redis key 与缓存相关常量
 */
public final class RedisConstants {

    private RedisConstants() {
    }

    /** 登录态 token 前缀 */
    public static final String LOGIN_TOKEN_PREFIX = "login:token:";
    /** 邮箱验证码 */
    public static final String EMAIL_CODE_PREFIX = "login:email:code:";
    /** 短信验证码 */
    public static final String SMS_CODE_PREFIX = "login:sms:code:";

    /** 科目列表缓存 */
    public static final String SUBJECT_LIST_KEY = "question:subject:all";
    /** 章节列表缓存 */
    public static final String CHAPTER_LIST_PREFIX = "question:chapter:list:";
    /** 热门题目缓存 */
    public static final String QUESTION_HOT_PREFIX = "question:hot:";
    /** 单题详情缓存 */
    public static final String QUESTION_DETAIL_PREFIX = "question:detail:";

    /** 考试排名 ZSet 前缀 */
    public static final String EXAM_RANK_PREFIX = "exam:rank:";
    /** 连续打卡天数 Hash 前缀 */
    public static final String CHECK_IN_PREFIX = "plan:checkin:";

    /** 接口限流计数前缀 */
    public static final String RATE_LIMIT_PREFIX = "ratelimit:";

    /** 验证码默认过期时间（秒） */
    public static final long CODE_TTL = 300L;
    /** 登录 token 默认过期时间（秒）= 7 天 */
    public static final long TOKEN_TTL = 7 * 24 * 3600L;
    /** 热门题目缓存过期时间（秒）= 30 分钟 */
    public static final long QUESTION_HOT_TTL = 1800L;
    /** 单题详情缓存过期时间（秒）= 10 分钟 */
    public static final long QUESTION_DETAIL_TTL = 600L;
}

package com.situ.kaoyanmax.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解，基于 Redis 计数实现
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 时间窗口内允许的请求次数，默认 60
     */
    int count() default 60;

    /**
     * 时间窗口（秒），默认 60
     */
    int seconds() default 60;

    /**
     * 限流维度：true=按用户限流，false=按 IP 限流
     */
    boolean byUser() default true;
}

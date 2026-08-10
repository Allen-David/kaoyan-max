package com.situ.kaoyanmax.common.aop;

import com.situ.kaoyanmax.common.annotation.RateLimit;
import com.situ.kaoyanmax.common.constant.RedisConstants;
import com.situ.kaoyanmax.common.context.UserContext;
import com.situ.kaoyanmax.common.exception.BizException;
import com.situ.kaoyanmax.common.result.ResultCode;
import com.situ.kaoyanmax.common.util.WebUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 接口限流切面，基于 Redis incr 计数
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String identity = rateLimit.byUser()
                ? String.valueOf(UserContext.getUserId())
                : WebUtils.getClientIp();
        String key = RedisConstants.RATE_LIMIT_PREFIX + joinPoint.getSignature().toShortString() + ":" + identity;

        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            stringRedisTemplate.expire(key, Duration.ofSeconds(rateLimit.seconds()));
        }
        if (count != null && count > rateLimit.count()) {
            log.warn("接口限流触发: key={}, count={}", key, count);
            throw new BizException(ResultCode.TOO_MANY_REQUESTS);
        }
        return joinPoint.proceed();
    }
}

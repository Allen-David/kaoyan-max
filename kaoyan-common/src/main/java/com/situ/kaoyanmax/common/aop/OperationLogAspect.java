package com.situ.kaoyanmax.common.aop;

import com.situ.kaoyanmax.common.annotation.OperationLog;
import com.situ.kaoyanmax.common.context.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 操作日志切面：记录操作人、方法、入参、耗时
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String method = signature.getDeclaringType().getSimpleName() + "#" + signature.getName();
        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername() != null ? UserContext.getUsername() : "anonymous";

        long start = System.currentTimeMillis();
        Object result;
        try {
            result = joinPoint.proceed();
            return result;
        } finally {
            long cost = System.currentTimeMillis() - start;
            log.info("[操作日志] desc={} user={}({}) method={} args={} cost={}ms",
                    operationLog.value(), username, userId, method,
                    Arrays.toString(joinPoint.getArgs()), cost);
        }
    }
}

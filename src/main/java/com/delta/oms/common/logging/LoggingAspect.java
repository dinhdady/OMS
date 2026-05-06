package com.delta.oms.common.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("execution(* com.delta.oms.auth.controller.*.*(..))")
    public Object logAuthControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "AUTH_CONTROLLER");
    }

    @Around("execution(* com.delta.oms.controller.*.*(..))")
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "CONTROLLER");
    }

    @Around("execution(* com.delta.oms.auth.service.*.*(..))")
    public Object logAuthServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "AUTH_SERVICE");
    }

    @Around("execution(* com.delta.oms.service.*.*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "SERVICE");
    }

    @Around("execution(* com.delta.oms.repository.*.*(..))")
    public Object logRepositoryMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "REPOSITORY");
    }

    private Object logMethodExecution(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        log.info("[{}] {}.{}() - START - Args: {}", layer, className, methodName, Arrays.toString(args));
        
        try {
            Object result = joinPoint.proceed();
            stopWatch.stop();
            
            log.info("[{}] {}.{}() - END - Duration: {}ms - Result: {}", 
                    layer, className, methodName, stopWatch.getTotalTimeMillis(), 
                    result != null ? result.getClass().getSimpleName() : "null");
            
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            log.error("[{}] {}.{}() - ERROR - Duration: {}ms - Exception: {}", 
                    layer, className, methodName, stopWatch.getTotalTimeMillis(), e.getMessage(), e);
            throw e;
        }
    }
}

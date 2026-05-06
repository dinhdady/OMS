package com.delta.oms.common.monitoring;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    private final ConcurrentHashMap<String, AtomicLong> methodCallCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> methodTotalTimes = new ConcurrentHashMap<>();

    @Around("execution(* com.delta.oms.service.*.*(..))")
    public Object monitorServicePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorPerformance(joinPoint, "SERVICE");
    }

    @Around("execution(* com.delta.oms.repository.*.*(..))")
    public Object monitorRepositoryPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorPerformance(joinPoint, "REPOSITORY");
    }

    @Around("execution(* com.delta.oms.controller.*.*(..))")
    public Object monitorControllerPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorPerformance(joinPoint, "CONTROLLER");
    }

    private Object monitorPerformance(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String methodKey = layer + "." + className + "." + methodName;
        
        try {
            Object result = joinPoint.proceed();
            stopWatch.stop();
            
            long executionTime = stopWatch.getTotalTimeMillis();
            
            // Update metrics
            methodCallCounts.computeIfAbsent(methodKey, k -> new AtomicLong(0)).incrementAndGet();
            methodTotalTimes.computeIfAbsent(methodKey, k -> new AtomicLong(0)).addAndGet(executionTime);
            
            // Log slow methods (> 1000ms)
            if (executionTime > 1000) {
                log.warn("SLOW METHOD DETECTED: {} took {}ms", methodKey, executionTime);
            }
            
            // Log very slow methods (> 5000ms)
            if (executionTime > 5000) {
                log.error("VERY SLOW METHOD DETECTED: {} took {}ms", methodKey, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            log.error("Method {} failed after {}ms", methodKey, stopWatch.getTotalTimeMillis(), e);
            throw e;
        }
    }

    public ConcurrentHashMap<String, AtomicLong> getMethodCallCounts() {
        return methodCallCounts;
    }

    public ConcurrentHashMap<String, AtomicLong> getMethodTotalTimes() {
        return methodTotalTimes;
    }

    public void logPerformanceMetrics() {
        log.info("=== Performance Metrics ===");
        methodCallCounts.forEach((method, count) -> {
            long totalTime = methodTotalTimes.get(method).get();
            long avgTime = count.get() > 0 ? totalTime / count.get() : 0;
            log.info("Method: {} | Calls: {} | Total: {}ms | Avg: {}ms", 
                    method, count.get(), totalTime, avgTime);
        });
        log.info("=== End Performance Metrics ===");
    }
}

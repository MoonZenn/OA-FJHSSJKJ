package com.pms.aspect;

import com.pms.annotation.Log;
import com.pms.utils.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class LogAspect {
    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);

    @Pointcut("@annotation(com.pms.annotation.Log)")
    public void logPointcut() {}

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);
        
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = method.getName();
        String operation = StringUtils.isNotBlank(logAnnotation.value()) ? logAnnotation.value() : methodName;
        
        logger.info("开始执行: {}.{} - {}", className, methodName, operation);
        
        Object result = point.proceed();
        
        long endTime = System.currentTimeMillis();
        logger.info("执行完成: {}.{} - {}，耗时: {}ms", className, methodName, operation, endTime - startTime);
        
        return result;
    }
}

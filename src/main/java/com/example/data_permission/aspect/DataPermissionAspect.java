package com.example.data_permission.aspect;

import com.example.data_permission.annotation.DataPermission;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DataPermissionAspect {
    
    private final PermissionService permissionService;
    
    @Around("@annotation(dataPermission)")
    public Object around(ProceedingJoinPoint joinPoint, DataPermission dataPermission) throws Throwable {
        log.debug("数据权限切面拦截，资源类型: {}, 操作: {}, 场景: {}", 
                 dataPermission.resourceType(), dataPermission.operation(), dataPermission.scenario());
        
        if (!dataPermission.enabled()) {
            return joinPoint.proceed();
        }
        
        PermissionResult result = permissionService.evaluatePermission(
                dataPermission.resourceType(), dataPermission.operation(), dataPermission.scenario());
        
        if (!result.hasDataAccess()) {
            log.warn("用户无数据访问权限，资源类型: {}, 操作: {}, 场景: {}", 
                    dataPermission.resourceType(), dataPermission.operation(), dataPermission.scenario());
            throw new SecurityException("无数据访问权限");
        }
        
        String filterCondition = result.getCombinedFilterCondition();
        Object[] args = joinPoint.getArgs();
        
        if (filterCondition != null && !filterCondition.trim().isEmpty()) {
            log.info("应用数据权限过滤条件: {}", filterCondition);
            
            if (args.length > 0) {
                Object arg = args[0];
                if (arg instanceof String && ((String) arg).contains("WHERE")) {
                    args[0] = ((String) arg) + " AND (" + filterCondition + ")";
                } else if (arg instanceof String) {
                    args[0] = "WHERE " + filterCondition;
                }
            }
        }
        
        return joinPoint.proceed(args);
    }
    
    @Around("@within(dataPermission)")
    public Object aroundClass(ProceedingJoinPoint joinPoint, DataPermission dataPermission) throws Throwable {
        if (joinPoint.getSignature() instanceof MethodSignature) {
            MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
            DataPermission methodAnnotation = methodSignature.getMethod().getAnnotation(DataPermission.class);
            
            if (methodAnnotation != null) {
                return around(joinPoint, methodAnnotation);
            }
        }
        
        return around(joinPoint, dataPermission);
    }
}
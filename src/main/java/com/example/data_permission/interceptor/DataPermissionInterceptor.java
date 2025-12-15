package com.example.data_permission.interceptor;

import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 数据权限拦截器 - JPA版本
 * 在JPA环境下，主要通过AOP切面和Repository层实现权限控制
 * 该类提供权限检查和过滤条件生成的核心功能
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataPermissionInterceptor {
    
    private final PermissionService permissionService;
    
    /**
     * 检查是否应该应用权限控制
     */
    public boolean shouldApplyPermission(String resourceType) {
        return resourceType != null && 
               (resourceType.contains("ACTIVITY") || 
                resourceType.contains("PROMOTION") || 
                resourceType.contains("ORDER"));
    }
    
    /**
     * 获取权限过滤条件
     */
    public String getPermissionFilter(String resourceType, String operation) {
        PermissionResult result = permissionService.evaluatePermission(resourceType, operation);
        
        if (result.hasDataAccess()) {
            String filterCondition = result.getCombinedFilterCondition();
            if (filterCondition != null && !filterCondition.trim().isEmpty()) {
                log.info("应用数据权限过滤，资源类型: {}, 过滤条件: {}", 
                        resourceType, filterCondition);
                return filterCondition;
            }
        } else {
            log.warn("用户无数据访问权限，资源类型: {}", resourceType);
            throw new SecurityException("无数据访问权限: " + resourceType);
        }
        
        return null;
    }
    
    /**
     * 检查权限
     */
    public boolean checkPermission(String resourceType, String operation) {
        try {
            PermissionResult result = permissionService.evaluatePermission(resourceType, operation);
            return result.hasDataAccess();
        } catch (Exception e) {
            log.error("权限检查失败: {}", e.getMessage(), e);
            return false;
        }
    }
}
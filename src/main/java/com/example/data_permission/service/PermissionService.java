package com.example.data_permission.service;

import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.engine.PermissionRuleEngine;
import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.repository.PermissionRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService {
    
    private final PermissionRuleEngine ruleEngine;
    private final PermissionRuleRepository permissionRuleRepository;
    private final UserContextService userContextService;
    
    public PermissionResult evaluatePermission(String resourceType, String operation) {
        return evaluatePermission(resourceType, operation, "");
    }
    
    public PermissionResult evaluatePermission(String resourceType, String operation, String scenario) {
        DataPermissionContext context = userContextService.getCurrentUserContext();
        context.setResourceType(resourceType);
        context.setOperation(operation);
        context.setScenario(scenario);
        
        return evaluatePermission(context);
    }
    
    public PermissionResult evaluatePermission(Long userId, String resourceType, String operation) {
        return evaluatePermission(userId, resourceType, operation, "");
    }
    
    public PermissionResult evaluatePermission(Long userId, String resourceType, String operation, String scenario) {
        DataPermissionContext context = userContextService.buildUserContext(userId);
        context.setResourceType(resourceType);
        context.setOperation(operation);
        context.setScenario(scenario);
        
        return evaluatePermission(context);
    }
    
    public PermissionResult evaluatePermission(DataPermissionContext context) {
        log.info("开始评估数据权限，用户ID: {}, 资源类型: {}, 操作: {}", 
                context.getUserId(), context.getResourceType(), context.getOperation());
        
        List<PermissionRule> applicableRules = permissionRuleRepository
                .findApplicableRules(context.getResourceType(), context.getOperation(), context.getScenario());
        
        if (applicableRules.isEmpty()) {
            log.warn("未找到适用的权限规则，用户ID: {}, 资源类型: {}", 
                    context.getUserId(), context.getResourceType());
            return PermissionResult.denied();
        }
        
        return ruleEngine.executeRules(applicableRules, context);
    }
    
    public boolean hasPermission(String resourceType, String operation) {
        PermissionResult result = evaluatePermission(resourceType, operation);
        return result.hasDataAccess();
    }
    
    public boolean hasPermission(Long userId, String resourceType, String operation) {
        PermissionResult result = evaluatePermission(userId, resourceType, operation);
        return result.hasDataAccess();
    }
    
    public String buildDataFilter(String resourceType, String operation) {
        PermissionResult result = evaluatePermission(resourceType, operation);
        return result.getCombinedFilterCondition();
    }
    
    public String buildDataFilter(Long userId, String resourceType, String operation) {
        PermissionResult result = evaluatePermission(userId, resourceType, operation);
        return result.getCombinedFilterCondition();
    }
}
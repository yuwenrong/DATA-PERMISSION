package com.example.data_permission.domain.permission.service;

import com.example.data_permission.domain.permission.aggregate.DataPermissionAggregate;
import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.domain.permission.repository.PermissionRuleRepository;
import com.example.data_permission.domain.user.entity.User;
import com.example.data_permission.domain.permission.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataPermissionDomainService {
    
    private final PermissionRuleRepository permissionRuleRepository;
    private final UserRepository userRepository;
    
    public PermissionResult evaluateDataPermission(DataPermissionContext context) {
        log.info("开始评估数据权限，用户ID: {}, 资源类型: {}", context.getUserId(), context.getResourceType());
        
        List<PermissionRule> applicableRules = permissionRuleRepository
                .findApplicableRules(context.getResourceType(), context.getOperation(), context.getScenario());
        
        if (applicableRules.isEmpty()) {
            log.warn("未找到适用的权限规则，用户ID: {}, 资源类型: {}", context.getUserId(), context.getResourceType());
            return PermissionResult.denied();
        }
        
        DataPermissionAggregate aggregate = new DataPermissionAggregate(applicableRules, context);
        PermissionResult result = aggregate.evaluatePermission();
        
        log.info("权限评估完成，用户ID: {}, 是否有权限: {}, 过滤条件: {}", 
                context.getUserId(), result.hasDataAccess(), result.getCombinedFilterCondition());
        
        return result;
    }
    
    public DataPermissionContext buildPermissionContext(Long userId, String resourceType, String operation) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        Set<String> roleCodes = user.getRoles().stream()
                .map(role -> role.getRoleCode())
                .collect(Collectors.toSet());
        
        return DataPermissionContext.builder()
                .userId(userId)
                .username(user.getUsername())
                .roleCodes(roleCodes)
                .departmentId(user.getDepartmentId())
                .organizationId(user.getOrganizationId())
                .regionCode(user.getRegionCode())
                .resourceType(resourceType)
                .operation(operation)
                .build();
    }
    
    public boolean hasPermission(Long userId, String resourceType, String operation) {
        DataPermissionContext context = buildPermissionContext(userId, resourceType, operation);
        PermissionResult result = evaluateDataPermission(context);
        return result.hasDataAccess();
    }
    
    public String buildDataFilter(Long userId, String resourceType, String operation) {
        DataPermissionContext context = buildPermissionContext(userId, resourceType, operation);
        PermissionResult result = evaluateDataPermission(context);
        return result.getCombinedFilterCondition();
    }
}
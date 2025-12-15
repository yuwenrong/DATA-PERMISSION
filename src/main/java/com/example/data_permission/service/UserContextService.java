package com.example.data_permission.service;

import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.user.entity.User;
import com.example.data_permission.domain.permission.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserContextService {
    
    private final UserRepository userRepository;
    
    public DataPermissionContext getCurrentUserContext() {
        Long currentUserId = getCurrentUserId();
        return buildUserContext(currentUserId);
    }
    
    public DataPermissionContext buildUserContext(Long userId) {
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        Set<String> roleCodes = user.getRoles().stream()
                .filter(role -> role.getEnabled() != null && role.getEnabled())
                .map(role -> role.getRoleCode())
                .collect(Collectors.toSet());
        
        return DataPermissionContext.builder()
                .userId(userId)
                .username(user.getUsername())
                .roleCodes(roleCodes)
                .departmentId(user.getDepartmentId())
                .organizationId(user.getOrganizationId())
                .regionCode(user.getRegionCode())
                .build();
    }
    
    private Long getCurrentUserId() {
        // 实际项目中应该从Spring Security或Token中获取当前用户ID
        // 这里为了演示，返回一个默认值
        return 1L;
    }
    
    public Set<String> getCurrentUserRoles() {
        DataPermissionContext context = getCurrentUserContext();
        return context.getRoleCodes();
    }
}
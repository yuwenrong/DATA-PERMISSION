package com.example.data_permission;

import com.example.data_permission.domain.permission.service.DataPermissionDomainService;
import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

@SpringBootTest
class DataPermissionSystemTest {

    @Autowired
    private DataPermissionDomainService permissionService;

    @Test
    void testPlatformAdminPermission() {
        // 测试平台管理员权限
        DataPermissionContext context = DataPermissionContext.builder()
                .userId(1L)
                .username("admin")
                .roleCodes(Set.of("PLATFORM_ADMIN"))
                .build();

        boolean hasPermission = permissionService.hasPermission(1L, "PROMOTION_ACTIVITY", "READ");
        System.out.println("平台管理员权限: " + hasPermission);
    }

    @Test
    void testMerchantPermission() {
        // 测试商家权限
        DataPermissionContext context = DataPermissionContext.builder()
                .userId(2L)
                .username("merchant1")
                .roleCodes(Set.of("MERCHANT"))
                .build();

        boolean hasPermission = permissionService.hasPermission(2L, "PROMOTION_ACTIVITY", "READ");
        System.out.println("商家权限: " + hasPermission);
    }

    @Test
    void testOperatorPermission() {
        // 测试运营权限
        DataPermissionContext context = DataPermissionContext.builder()
                .userId(3L)
                .username("operator1")
                .roleCodes(Set.of("OPERATOR"))
                .regionCode("BEIJING")
                .build();

        boolean hasPermission = permissionService.hasPermission(3L, "PROMOTION_ACTIVITY", "READ");
        System.out.println("运营权限: " + hasPermission);
    }
}
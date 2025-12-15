package com.example.data_permission.controller;

import com.example.data_permission.annotation.DataPermission;
import com.example.data_permission.domain.business.entity.PromotionActivity;
import com.example.data_permission.service.PromotionActivityService;
import com.example.data_permission.service.UserContextService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {
    
    private final PromotionActivityService promotionActivityService;
    private final UserContextService userContextService;
    
    /**
     * 测试活动列表权限 - 业务员只能看自己创建的且已生效的活动
     */
    @GetMapping("/activities/list")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ", scenario = "ACTIVITY_LIST_QUERY")
    public ResponseEntity<Map<String, Object>> getActivityList() {
        var currentContext = userContextService.getCurrentUserContext();
        List<PromotionActivity> activities = promotionActivityService.findActivitiesForCurrentUser();
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentUser", currentContext.getUsername());
        result.put("roles", currentContext.getRoleCodes());
        result.put("scenario", "ACTIVITY_LIST_QUERY");
        result.put("count", activities.size());
        result.put("activities", activities);
        
        log.info("测试场景: {} 用户 {} 角色 {} 查询到 {} 条活动记录", 
                "ACTIVITY_LIST_QUERY", currentContext.getUsername(), currentContext.getRoleCodes(), activities.size());
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 测试活动详情权限 - 业务员可以查看自己创建的所有活动详情
     */
    @GetMapping("/activities/detail/{id}")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ", scenario = "ACTIVITY_DETAIL_VIEW")
    public ResponseEntity<Map<String, Object>> getActivityDetail(@PathVariable Long id) {
        var currentContext = userContextService.getCurrentUserContext();
        PromotionActivity activity = promotionActivityService.findActivityById(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentUser", currentContext.getUsername());
        result.put("roles", currentContext.getRoleCodes());
        result.put("scenario", "ACTIVITY_DETAIL_VIEW");
        result.put("activity", activity);
        
        log.info("测试场景: {} 用户 {} 角色 {} 查看活动详情 ID {}", 
                "ACTIVITY_DETAIL_VIEW", currentContext.getUsername(), currentContext.getRoleCodes(), id);
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 测试不同场景的权限对比
     */
    @GetMapping("/activities/scenarios")
    public ResponseEntity<Map<String, Object>> testDifferentScenarios() {
        var currentContext = userContextService.getCurrentUserContext();
        
        // 场景1: 活动列表查询（业务员只能看自己创建的已生效活动）
        List<PromotionActivity> listActivities = promotionActivityService.findActivitiesForCurrentUser("ACTIVITY_LIST_QUERY");
        
        // 场景2: 活动详情查看（业务员可以看自己创建的所有活动）
        List<PromotionActivity> detailActivities = promotionActivityService.findActivitiesForCurrentUser("ACTIVITY_DETAIL_VIEW");
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentUser", currentContext.getUsername());
        result.put("roles", currentContext.getRoleCodes());
        result.put("listQuery", Map.of(
            "scenario", "ACTIVITY_LIST_QUERY",
            "description", "活动列表查询（只能看自己创建的已生效活动）",
            "count", listActivities.size(),
            "activities", listActivities
        ));
        result.put("detailView", Map.of(
            "scenario", "ACTIVITY_DETAIL_VIEW", 
            "description", "活动详情查看（可以看自己创建的所有活动）",
            "count", detailActivities.size(),
            "activities", detailActivities
        ));
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取当前用户权限信息
     */
    @GetMapping("/current-user")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        var currentContext = userContextService.getCurrentUserContext();
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", currentContext.getUserId());
        result.put("username", currentContext.getUsername());
        result.put("roles", currentContext.getRoleCodes());
        result.put("regionCode", currentContext.getRegionCode());
        result.put("departmentId", currentContext.getDepartmentId());
        result.put("organizationId", currentContext.getOrganizationId());
        
        return ResponseEntity.ok(result);
    }
}
package com.example.data_permission.service;

import com.example.data_permission.annotation.DataPermission;
import com.example.data_permission.domain.business.entity.PromotionActivity;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.domain.permission.repository.PromotionActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PromotionActivityService {
    
    private final PromotionActivityRepository activityRepository;
    private final PermissionService permissionService;
    private final UserContextService userContextService;
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public List<PromotionActivity> findActivitiesForCurrentUser() {
        return findActivitiesForCurrentUser("ACTIVITY_LIST_QUERY");
    }
    
    public List<PromotionActivity> findActivitiesForCurrentUser(String scenario) {
        var currentContext = userContextService.getCurrentUserContext();
        List<PromotionActivity> activities;
        
        // 根据用户角色和场景应用不同的权限规则
        if (currentContext.getRoleCodes().contains("PLATFORM_ADMIN")) {
            // 平台管理员查看所有活动
            activities = activityRepository.findAll();
        } else if (currentContext.getRoleCodes().contains("MERCHANT")) {
            // 商家查看自己的活动
            activities = activityRepository.findByMerchantId(currentContext.getUserId());
        } else if (currentContext.getRoleCodes().contains("BUSINESS") && "ACTIVITY_LIST_QUERY".equals(scenario)) {
            // 业务员在活动列表查询时，只能查看自己创建的且已生效的活动
            activities = activityRepository.findByCreatedByAndStatus(
                currentContext.getUserId(), 
                PromotionActivity.ActivityStatus.RUNNING
            );
        } else if (currentContext.getRoleCodes().contains("BUSINESS")) {
            // 业务员在其他场景下查看自己创建的活动
            activities = activityRepository.findByCreatedBy(currentContext.getUserId());
        } else if (currentContext.getRoleCodes().contains("OPERATOR")) {
            // 运营查看本区域活动
            activities = activityRepository.findByRegionCode(currentContext.getRegionCode());
        } else {
            // 其他角色默认无权限
            activities = List.of();
        }
        
        log.info("用户 {} 查询活动，角色: {}, 场景: {}, 返回 {} 条记录", 
                currentContext.getUserId(), currentContext.getRoleCodes(), scenario, activities.size());
        
        return activities;
    }
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public PromotionActivity findActivityById(Long id) {
        PromotionActivity activity = activityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("活动不存在: " + id));
        
        // 验证数据权限
        if (!hasPermissionToAccess(activity)) {
            throw new SecurityException("无权访问该活动");
        }
        
        return activity;
    }
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public List<PromotionActivity> findActivitiesByMerchant(Long merchantId) {
        return activityRepository.findByMerchantId(merchantId);
    }
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public List<PromotionActivity> findActivitiesByRegion(String regionCode) {
        return activityRepository.findByRegionCode(regionCode);
    }
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "CREATE")
    public PromotionActivity createActivity(PromotionActivity activity) {
        // 设置当前用户信息到活动记录
        var currentContext = userContextService.getCurrentUserContext();
        if (activity.getMerchantId() == null) {
            // 假设当前用户是商家，设置商家ID
            activity.setMerchantId(currentContext.getUserId());
        }
        if (activity.getRegionCode() == null) {
            activity.setRegionCode(currentContext.getRegionCode());
        }
        if (activity.getDepartmentId() == null) {
            activity.setDepartmentId(currentContext.getDepartmentId());
        }
        if (activity.getOrganizationId() == null) {
            activity.setOrganizationId(currentContext.getOrganizationId());
        }
        
        activity.setCreatedTime(LocalDateTime.now());
        activity.setUpdatedTime(LocalDateTime.now());
        
        return activityRepository.save(activity);
    }
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "UPDATE")
    public PromotionActivity updateActivity(Long id, PromotionActivity activity) {
        PromotionActivity existing = findActivityById(id);
        
        // 更新字段
        existing.setActivityName(activity.getActivityName());
        existing.setDescription(activity.getDescription());
        existing.setStartTime(activity.getStartTime());
        existing.setEndTime(activity.getEndTime());
        existing.setBudgetAmount(activity.getBudgetAmount());
        existing.setStatus(activity.getStatus());
        existing.setUpdatedTime(LocalDateTime.now());
        
        return activityRepository.save(existing);
    }
    
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "DELETE")
    public void deleteActivity(Long id) {
        PromotionActivity existing = findActivityById(id);
        activityRepository.delete(existing);
    }
    
    public List<PromotionActivity> findActivitiesWithPermissionCheck() {
        var currentContext = userContextService.getCurrentUserContext();
        PermissionResult result = permissionService.evaluatePermission(
                currentContext.getUserId(), "PROMOTION_ACTIVITY", "READ");
        
        if (!result.hasDataAccess()) {
            log.warn("用户 {} 无权限查看促销活动", currentContext.getUserId());
            return List.of();
        }
        
        // 根据权限结果应用过滤
        return findActivitiesForCurrentUser();
    }
    
    private boolean hasPermissionToAccess(PromotionActivity activity) {
        PermissionResult result = permissionService.evaluatePermission("PROMOTION_ACTIVITY", "READ");
        
        if (!result.hasDataAccess()) {
            return false;
        }
        
        // 这里可以根据具体的业务规则进行更细粒度的权限检查
        var currentContext = userContextService.getCurrentUserContext();
        
        // 平台管理员可以查看所有活动
        if (currentContext.getRoleCodes().contains("PLATFORM_ADMIN")) {
            return true;
        }
        
        // 商家只能查看自己的活动
        if (currentContext.getRoleCodes().contains("MERCHANT")) {
            return activity.getMerchantId().equals(currentContext.getUserId());
        }
        
        // 运营只能查看本区域的活动
        if (currentContext.getRoleCodes().contains("OPERATOR")) {
            return activity.getRegionCode().equals(currentContext.getRegionCode());
        }
        
        return false;
    }
}
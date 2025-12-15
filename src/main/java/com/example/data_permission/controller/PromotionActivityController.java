package com.example.data_permission.controller;

import com.example.data_permission.annotation.DataPermission;
import com.example.data_permission.domain.business.entity.PromotionActivity;
import com.example.data_permission.service.PromotionActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promotion-activities")
@RequiredArgsConstructor
public class PromotionActivityController {
    
    private final PromotionActivityService promotionActivityService;
    
    @GetMapping
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ", scenario = "ACTIVITY_LIST_QUERY")
    public ResponseEntity<List<PromotionActivity>> getActivities() {
        List<PromotionActivity> activities = promotionActivityService.findActivitiesForCurrentUser();
        return ResponseEntity.ok(activities);
    }
    
    @GetMapping("/{id}")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public ResponseEntity<PromotionActivity> getActivity(@PathVariable Long id) {
        PromotionActivity activity = promotionActivityService.findActivityById(id);
        return ResponseEntity.ok(activity);
    }
    
    @PostMapping
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "CREATE")
    public ResponseEntity<PromotionActivity> createActivity(@RequestBody PromotionActivity activity) {
        PromotionActivity created = promotionActivityService.createActivity(activity);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/{id}")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "UPDATE")
    public ResponseEntity<PromotionActivity> updateActivity(@PathVariable Long id, 
                                                           @RequestBody PromotionActivity activity) {
        PromotionActivity updated = promotionActivityService.updateActivity(id, activity);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "DELETE")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        promotionActivityService.deleteActivity(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/merchant/{merchantId}")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public ResponseEntity<List<PromotionActivity>> getActivitiesByMerchant(@PathVariable Long merchantId) {
        List<PromotionActivity> activities = promotionActivityService.findActivitiesByMerchant(merchantId);
        return ResponseEntity.ok(activities);
    }
    
    @GetMapping("/region/{regionCode}")
    @DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
    public ResponseEntity<List<PromotionActivity>> getActivitiesByRegion(@PathVariable String regionCode) {
        List<PromotionActivity> activities = promotionActivityService.findActivitiesByRegion(regionCode);
        return ResponseEntity.ok(activities);
    }
}
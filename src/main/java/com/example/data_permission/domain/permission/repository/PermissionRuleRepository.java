package com.example.data_permission.domain.permission.repository;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PermissionRuleRepository extends JpaRepository<PermissionRule, Long> {
    
    @Query("SELECT pr FROM PermissionRule pr " +
           "WHERE pr.enabled = true " +
           "AND (:resourceType IS NULL OR :resourceType = '' OR pr.ruleCode LIKE %:resourceType%) " +
           "AND (:operation IS NULL OR :operation = '' OR pr.ruleCode LIKE %:operation%) " +
           "ORDER BY pr.priority ASC")
    List<PermissionRule> findApplicableRules(@Param("resourceType") String resourceType, 
                                           @Param("operation") String operation);
    
    List<PermissionRule> findByDimensionOrderByPriorityAsc(String dimension);
    
    List<PermissionRule> findByEnabledTrueOrderByPriorityAsc();
}
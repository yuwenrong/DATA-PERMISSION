package com.example.data_permission.domain.permission.repository;

import com.example.data_permission.domain.business.entity.PromotionActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PromotionActivityRepository extends JpaRepository<PromotionActivity, Long> {
    
    List<PromotionActivity> findByMerchantId(Long merchantId);
    
    List<PromotionActivity> findByRegionCode(String regionCode);
    
    List<PromotionActivity> findByDepartmentId(Long departmentId);
    
    List<PromotionActivity> findByOrganizationId(Long organizationId);
    
    List<PromotionActivity> findByStatus(PromotionActivity.ActivityStatus status);
    
    List<PromotionActivity> findByCreatedBy(Long createdBy);
    
    List<PromotionActivity> findByCreatedByAndStatus(Long createdBy, PromotionActivity.ActivityStatus status);
    
    @Query("SELECT pa FROM PromotionActivity pa WHERE pa.startTime <= :currentTime AND pa.endTime >= :currentTime")
    List<PromotionActivity> findRunningActivities(@Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT pa FROM PromotionActivity pa WHERE pa.merchantId = :merchantId AND pa.regionCode = :regionCode")
    List<PromotionActivity> findByMerchantIdAndRegionCode(@Param("merchantId") Long merchantId, 
                                                         @Param("regionCode") String regionCode);
    
    @Query("SELECT pa FROM PromotionActivity pa WHERE " +
           "(:merchantId IS NULL OR pa.merchantId = :merchantId) AND " +
           "(:regionCode IS NULL OR pa.regionCode = :regionCode) AND " +
           "(:departmentId IS NULL OR pa.departmentId = :departmentId) AND " +
           "(:organizationId IS NULL OR pa.organizationId = :organizationId)")
    List<PromotionActivity> findByMultipleConditions(@Param("merchantId") Long merchantId,
                                                    @Param("regionCode") String regionCode,
                                                    @Param("departmentId") Long departmentId,
                                                    @Param("organizationId") Long organizationId);

}
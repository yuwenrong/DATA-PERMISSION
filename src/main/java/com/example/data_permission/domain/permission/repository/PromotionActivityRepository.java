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
    
    @Query(value = "SELECT * FROM promotion_activity WHERE " + 
                   "1=1 AND (" + 
                   "CASE " +
                   "WHEN :condition IS NOT NULL AND :condition != '' THEN " +
                   "   (CASE WHEN :condition LIKE '%merchant_id%' THEN " +
                   "      CASE WHEN :condition LIKE '%= %' THEN merchant_id = SUBSTRING(SUBSTRING(:condition, LOCATE('merchant_id = ', :condition) + 14, 100), 1, LOCATE(' ', SUBSTRING(SUBSTRING(:condition, LOCATE('merchant_id = ', :condition) + 14, 100))) - 1) " +
                   "      ELSE merchant_id END " +
                   "   ELSE 1=1 END AND " +
                   "   CASE WHEN :condition LIKE '%region_code%' THEN " +
                   "      CASE WHEN :condition LIKE '%= %' THEN region_code = SUBSTRING(SUBSTRING(:condition, LOCATE('region_code = ', :condition) + 13, 100), 1, LOCATE(' ', SUBSTRING(SUBSTRING(:condition, LOCATE('region_code = ', :condition) + 13, 100))) - 1) " +
                   "      ELSE region_code END " +
                   "   ELSE 1=1 END " +
                   "ELSE 1=1 END " +
                   ")", nativeQuery = true)
    List<PromotionActivity> findByCustomCondition(@Param("condition") String condition);
}
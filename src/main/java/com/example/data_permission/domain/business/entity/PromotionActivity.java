package com.example.data_permission.domain.business.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "promotion_activity")
public class PromotionActivity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String activityCode;
    
    @Column(nullable = false)
    private String activityName;
    
    private String description;
    
    @Column(name = "merchant_id")
    private Long merchantId;
    
    @Column(name = "merchant_name")
    private String merchantName;
    
    @Column(name = "region_code")
    private String regionCode;
    
    @Column(name = "department_id")
    private Long departmentId;
    
    @Column(name = "organization_id")
    private Long organizationId;
    
    @Column(name = "created_by")
    private Long createdBy;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityStatus status;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "budget_amount")
    private BigDecimal budgetAmount;
    
    @Column(name = "actual_amount")
    private BigDecimal actualAmount;
    
    @Column(name = "created_time")
    private LocalDateTime createdTime;
    
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
    
    @PrePersist
    public void prePersist() {
        this.createdTime = LocalDateTime.now();
        this.updatedTime = LocalDateTime.now();
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedTime = LocalDateTime.now();
    }
    
    public enum ActivityStatus {
        DRAFT("草稿"),
        PENDING("待审核"),
        APPROVED("已通过"),
        RUNNING("进行中"),
        PAUSED("已暂停"),
        COMPLETED("已完成"),
        CANCELLED("已取消");
        
        private final String description;
        
        ActivityStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
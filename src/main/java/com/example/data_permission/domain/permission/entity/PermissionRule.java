package com.example.data_permission.domain.permission.entity;

import com.example.data_permission.domain.permission.valueobject.PermissionDimension;
import com.example.data_permission.domain.permission.valueobject.RuleCondition;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "permission_rule")
public class PermissionRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String ruleCode;
    
    @Column(nullable = false)
    private String ruleName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PermissionDimension dimension;
    
    @Lob
    private String description;
    
    @OneToMany(mappedBy = "permissionRule", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RuleCondition> conditions;
    
    @Column(nullable = false)
    private Integer priority;
    
    @Column(nullable = false)
    private Boolean enabled;
    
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
}
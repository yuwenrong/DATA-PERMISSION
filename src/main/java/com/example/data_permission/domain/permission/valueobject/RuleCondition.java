package com.example.data_permission.domain.permission.valueobject;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "rule_condition")
public class RuleCondition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id")
    private PermissionRule permissionRule;
    
    @Column(nullable = false)
    private String fieldName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConditionOperator operator;
    
    @Column(nullable = false)
    private String expectedValue;
    
    @Column(nullable = false)
    private String dataType;
    
    public enum ConditionOperator {
        EQUALS("等于"),
        NOT_EQUALS("不等于"),
        GREATER_THAN("大于"),
        LESS_THAN("小于"),
        GREATER_THAN_OR_EQUAL("大于等于"),
        LESS_THAN_OR_EQUAL("小于等于"),
        IN("在...之中"),
        NOT_IN("不在...之中"),
        LIKE("模糊匹配"),
        IS_NULL("为空"),
        IS_NOT_NULL("不为空");
        
        private final String description;
        
        ConditionOperator(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
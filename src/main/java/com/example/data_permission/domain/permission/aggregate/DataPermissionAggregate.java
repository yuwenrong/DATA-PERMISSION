package com.example.data_permission.domain.permission.aggregate;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.domain.permission.valueobject.RuleCondition;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataPermissionAggregate {
    
    private List<PermissionRule> rules;
    private DataPermissionContext context;
    
    public PermissionResult evaluatePermission() {
        PermissionResult result = new PermissionResult();
        
        for (PermissionRule rule : rules) {
            if (!rule.getEnabled()) {
                continue;
            }
            
            if (evaluateRule(rule, context)) {
                result.addAllowedDataIds(rule.getRuleCode(), extractDataIds(rule));
                result.addFilterCondition(rule.getRuleCode(), buildFilterCondition(rule));
            }
        }
        
        return result;
    }
    
    private boolean evaluateRule(PermissionRule rule, DataPermissionContext context) {
        return rule.getConditions().stream()
                .allMatch(condition -> evaluateCondition(condition, context));
    }
    
    private boolean evaluateCondition(RuleCondition condition, DataPermissionContext context) {
        Object actualValue = getActualValue(condition.getFieldName(), context);
        Object expectedValue = parseExpectedValue(condition.getExpectedValue(), condition.getDataType());
        
        return switch (condition.getOperator()) {
            case EQUALS -> actualValue.equals(expectedValue);
            case NOT_EQUALS -> !actualValue.equals(expectedValue);
            case IN -> ((Set<?>) expectedValue).contains(actualValue);
            case NOT_IN -> !((Set<?>) expectedValue).contains(actualValue);
            case LIKE -> actualValue.toString().contains(expectedValue.toString());
            case IS_NULL -> actualValue == null;
            case IS_NOT_NULL -> actualValue != null;
            default -> false;
        };
    }
    
    private Object getActualValue(String fieldName, DataPermissionContext context) {
        return switch (fieldName) {
            case "userId" -> context.getUserId();
            case "roleCodes" -> context.getRoleCodes();
            case "departmentId" -> context.getDepartmentId();
            case "organizationId" -> context.getOrganizationId();
            case "regionCode" -> context.getRegionCode();
            default -> context.getAdditionalData().get(fieldName);
        };
    }
    
    private Object parseExpectedValue(String value, String dataType) {
        return switch (dataType.toLowerCase()) {
            case "string" -> value;
            case "long" -> Long.parseLong(value);
            case "integer" -> Integer.parseInt(value);
            case "set" -> Set.of(value.split(","));
            default -> value;
        };
    }
    
    private Set<String> extractDataIds(PermissionRule rule) {
        return Set.of(); // 实际实现中可以根据规则提取具体的数据ID
    }
    
    private String buildFilterCondition(PermissionRule rule) {
        StringBuilder condition = new StringBuilder();
        rule.getConditions().forEach(cond -> {
            if (condition.length() > 0) {
                condition.append(" AND ");
            }
            condition.append(cond.getFieldName())
                    .append(" ")
                    .append(getOperatorSymbol(cond.getOperator()))
                    .append(" ")
                    .append(cond.getExpectedValue());
        });
        return condition.toString();
    }
    
    private String getOperatorSymbol(RuleCondition.ConditionOperator operator) {
        return switch (operator) {
            case EQUALS -> "=";
            case NOT_EQUALS -> "!=";
            case GREATER_THAN -> ">";
            case LESS_THAN -> "<";
            case GREATER_THAN_OR_EQUAL -> ">=";
            case LESS_THAN_OR_EQUAL -> "<=";
            case IN -> "IN";
            case NOT_IN -> "NOT IN";
            case LIKE -> "LIKE";
            case IS_NULL -> "IS NULL";
            case IS_NOT_NULL -> "IS NOT NULL";
            default -> "=";
        };
    }
}
package com.example.data_permission.engine.rule;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import lombok.extern.slf4j.Slf4j;
import org.jeasy.rules.annotation.Action;
import org.jeasy.rules.annotation.Condition;
import org.jeasy.rules.annotation.Fact;
import org.jeasy.rules.annotation.Priority;
import org.jeasy.rules.annotation.Rule;
import org.jeasy.rules.core.RuleBuilder;

@Rule(name = "DataPermissionRule", description = "数据权限规则")
@Slf4j
public class DataPermissionRule extends org.jeasy.rules.core.Rule {
    
    private final PermissionRule permissionRule;
    
    public DataPermissionRule(PermissionRule permissionRule) {
        this.permissionRule = permissionRule;
        configureRule();
    }
    
    private void configureRule() {
        this.setName(permissionRule.getRuleName());
        this.setDescription(permissionRule.getDescription());
        this.setPriority(permissionRule.getPriority());
    }
    
    @Condition
    public boolean when(@Fact("context") DataPermissionContext context) {
        log.debug("评估规则: {}, 用户ID: {}", permissionRule.getRuleCode(), context.getUserId());
        
        return permissionRule.getConditions().stream()
                .allMatch(condition -> evaluateCondition(condition, context));
    }
    
    @Action
    public void then(@Fact("context") DataPermissionContext context, 
                    @Fact("result") PermissionResult result) {
        log.info("规则匹配成功: {}, 用户ID: {}", permissionRule.getRuleCode(), context.getUserId());
        
        String filterCondition = buildFilterCondition();
        if (filterCondition != null && !filterCondition.trim().isEmpty()) {
            result.addFilterCondition(permissionRule.getRuleCode(), filterCondition);
        }
        
        // 如果规则允许访问，标记为已授权
        if (isAccessAllowed()) {
            result.setAccessGranted(true);
        }
    }
    
    private boolean evaluateCondition(com.example.data_permission.domain.permission.valueobject.RuleCondition condition, 
                                    DataPermissionContext context) {
        Object actualValue = getActualValue(condition.getFieldName(), context);
        Object expectedValue = parseExpectedValue(condition.getExpectedValue(), condition.getDataType());
        
        return switch (condition.getOperator()) {
            case EQUALS -> isEqual(actualValue, expectedValue);
            case NOT_EQUALS -> !isEqual(actualValue, expectedValue);
            case GREATER_THAN -> compare(actualValue, expectedValue) > 0;
            case LESS_THAN -> compare(actualValue, expectedValue) < 0;
            case GREATER_THAN_OR_EQUAL -> compare(actualValue, expectedValue) >= 0;
            case LESS_THAN_OR_EQUAL -> compare(actualValue, expectedValue) <= 0;
            case IN -> isIn(actualValue, expectedValue);
            case NOT_IN -> !isIn(actualValue, expectedValue);
            case LIKE -> isLike(actualValue, expectedValue);
            case IS_NULL -> actualValue == null;
            case IS_NOT_NULL -> actualValue != null;
        };
    }
    
    private Object getActualValue(String fieldName, DataPermissionContext context) {
        return switch (fieldName) {
            case "userId" -> context.getUserId();
            case "roleCodes" -> context.getRoleCodes();
            case "departmentId" -> context.getDepartmentId();
            case "organizationId" -> context.getOrganizationId();
            case "regionCode" -> context.getRegionCode();
            case "resourceType" -> context.getResourceType();
            case "operation" -> context.getOperation();
            default -> context.getAdditionalData() != null ? 
                    context.getAdditionalData().get(fieldName) : null;
        };
    }
    
    private Object parseExpectedValue(String value, String dataType) {
        if (value == null) return null;
        
        return switch (dataType.toLowerCase()) {
            case "string" -> value;
            case "long" -> Long.parseLong(value);
            case "integer" -> Integer.parseInt(value);
            case "double" -> Double.parseDouble(value);
            case "boolean" -> Boolean.parseBoolean(value);
            case "set", "list" -> value.split(",");
            default -> value;
        };
    }
    
    private boolean isEqual(Object actual, Object expected) {
        if (actual == null && expected == null) return true;
        if (actual == null || expected == null) return false;
        
        if (expected.getClass().isArray()) {
            String[] expectedArray = (String[]) expected;
            for (String item : expectedArray) {
                if (actual.toString().equals(item.trim())) {
                    return true;
                }
            }
            return false;
        }
        
        return actual.equals(expected);
    }
    
    @SuppressWarnings("unchecked")
    private boolean isIn(Object actual, Object expected) {
        if (expected.getClass().isArray()) {
            String[] expectedArray = (String[]) expected;
            for (String item : expectedArray) {
                if (actual.toString().equals(item.trim())) {
                    return true;
                }
            }
            return false;
        }
        
        return expected.toString().contains(actual.toString());
    }
    
    private boolean isLike(Object actual, Object expected) {
        if (actual == null || expected == null) return false;
        return actual.toString().contains(expected.toString());
    }
    
    private int compare(Object actual, Object expected) {
        if (actual instanceof Comparable && expected instanceof Comparable) {
            return ((Comparable<Object>) actual).compareTo(expected);
        }
        return actual.toString().compareTo(expected.toString());
    }
    
    private String buildFilterCondition() {
        StringBuilder condition = new StringBuilder();
        permissionRule.getConditions().forEach(cond -> {
            if (condition.length() > 0) {
                condition.append(" AND ");
            }
            condition.append(cond.getFieldName())
                    .append(" ")
                    .append(getOperatorSymbol(cond.getOperator()))
                    .append(" ");
            
            if (cond.getOperator() == com.example.data_permission.domain.permission.valueobject.RuleCondition.ConditionOperator.IN ||
                cond.getOperator() == com.example.data_permission.domain.permission.valueobject.RuleCondition.ConditionOperator.NOT_IN) {
                condition.append("(").append(cond.getExpectedValue()).append(")");
            } else if (cond.getOperator() == com.example.data_permission.domain.permission.valueobject.RuleCondition.ConditionOperator.LIKE) {
                condition.append("'%").append(cond.getExpectedValue()).append("%'");
            } else {
                condition.append("'").append(cond.getExpectedValue()).append("'");
            }
        });
        return condition.toString();
    }
    
    private String getOperatorSymbol(com.example.data_permission.domain.permission.valueobject.RuleCondition.ConditionOperator operator) {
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
    
    private boolean isAccessAllowed() {
        return permissionRule.getEnabled() != null && permissionRule.getEnabled();
    }
}
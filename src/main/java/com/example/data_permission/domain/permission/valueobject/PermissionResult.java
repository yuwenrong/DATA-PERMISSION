package com.example.data_permission.domain.permission.valueobject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResult {
    
    private Map<String, Set<String>> allowedDataIds = new HashMap<>();
    private Map<String, String> filterConditions = new HashMap<>();
    private boolean accessGranted = false;
    
    public void addAllowedDataIds(String ruleCode, Set<String> dataIds) {
        allowedDataIds.put(ruleCode, dataIds);
        accessGranted = true;
    }
    
    public void addFilterCondition(String ruleCode, String condition) {
        filterConditions.put(ruleCode, condition);
        accessGranted = true;
    }
    
    public Set<String> getAllAllowedDataIds() {
        return allowedDataIds.values().stream()
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }
    
    public String getCombinedFilterCondition() {
        return filterConditions.values().stream()
                .filter(condition -> condition != null && !condition.trim().isEmpty())
                .collect(Collectors.joining(" OR "));
    }
    
    public boolean hasDataAccess() {
        return accessGranted;
    }
    
    public static PermissionResult denied() {
        PermissionResult result = new PermissionResult();
        result.setAccessGranted(false);
        return result;
    }
    
    public static PermissionResult granted() {
        PermissionResult result = new PermissionResult();
        result.setAccessGranted(true);
        return result;
    }
}
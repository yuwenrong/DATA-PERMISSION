package com.example.data_permission.domain.permission.valueobject;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataPermissionContext {
    
    private Long userId;
    private String username;
    private Set<String> roleCodes;
    private Long departmentId;
    private Long organizationId;
    private String regionCode;
    private String resourceType;
    private String operation;
    private String scenario;
    private Map<String, Object> additionalData;
    
    public static DataPermissionContextBuilder builder() {
        return new DataPermissionContextBuilder();
    }
    
    public static class DataPermissionContextBuilder {
        private Long userId;
        private String username;
        private Set<String> roleCodes;
        private Long departmentId;
        private Long organizationId;
        private String regionCode;
        private String resourceType;
        private String operation;
        private String scenario;
        private Map<String, Object> additionalData;
        
        public DataPermissionContextBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }
        
        public DataPermissionContextBuilder username(String username) {
            this.username = username;
            return this;
        }
        
        public DataPermissionContextBuilder roleCodes(Set<String> roleCodes) {
            this.roleCodes = roleCodes;
            return this;
        }
        
        public DataPermissionContextBuilder departmentId(Long departmentId) {
            this.departmentId = departmentId;
            return this;
        }
        
        public DataPermissionContextBuilder organizationId(Long organizationId) {
            this.organizationId = organizationId;
            return this;
        }
        
        public DataPermissionContextBuilder regionCode(String regionCode) {
            this.regionCode = regionCode;
            return this;
        }
        
        public DataPermissionContextBuilder resourceType(String resourceType) {
            this.resourceType = resourceType;
            return this;
        }
        
        public DataPermissionContextBuilder operation(String operation) {
            this.operation = operation;
            return this;
        }
        
        public DataPermissionContextBuilder scenario(String scenario) {
            this.scenario = scenario;
            return this;
        }
        
        public DataPermissionContextBuilder additionalData(Map<String, Object> additionalData) {
            this.additionalData = additionalData;
            return this;
        }
        
        public DataPermissionContext build() {
            return new DataPermissionContext(
                userId, username, roleCodes, departmentId, 
                organizationId, regionCode, resourceType, 
                operation, scenario, additionalData
            );
        }
    }
}
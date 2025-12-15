package com.example.data_permission.domain.permission.valueobject;

public enum PermissionDimension {
    USER("用户维度"),
    ROLE("角色维度"),
    DEPARTMENT("部门维度"),
    REGION("区域维度"),
    ORGANIZATION("组织维度"),
    CUSTOM("自定义维度");
    
    private final String description;
    
    PermissionDimension(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
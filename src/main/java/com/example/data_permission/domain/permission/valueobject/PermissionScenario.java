package com.example.data_permission.domain.permission.valueobject;

public enum PermissionScenario {
    ACTIVITY_LIST_QUERY("活动列表查询"),
    ACTIVITY_DETAIL_VIEW("活动详情查看"),
    ACTIVITY_CREATE("活动创建"),
    ACTIVITY_UPDATE("活动更新"),
    ACTIVITY_DELETE("活动删除"),
    ACTIVITY_EXPORT("活动导出"),
    ORDER_LIST_QUERY("订单列表查询"),
    ORDER_DETAIL_VIEW("订单详情查看");
    
    private final String description;
    
    PermissionScenario(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
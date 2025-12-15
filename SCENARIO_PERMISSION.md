# 场景化权限控制实现

## 概述

本系统实现了基于"角色+场景"的复合权限控制，支持不同场景下的精细化权限管理。

## 核心概念

### 1. 权限维度 (PermissionDimension)
- **ROLE**: 角色维度
- **USER**: 用户维度  
- **DEPARTMENT**: 部门维度
- **REGION**: 区域维度
- **ORGANIZATION**: 组织维度

### 2. 权限场景 (PermissionScenario)
- **ACTIVITY_LIST_QUERY**: 活动列表查询
- **ACTIVITY_DETAIL_VIEW**: 活动详情查看
- **ACTIVITY_CREATE**: 活动创建
- **ACTIVITY_UPDATE**: 活动更新
- **ACTIVITY_DELETE**: 活动删除

### 3. 权限规则示例

#### 平台管理员
```json
{
  "ruleCode": "PLATFORM_ADMIN_ALL_ACCESS",
  "ruleName": "平台管理员全部访问权限", 
  "conditions": [
    {
      "fieldName": "roleCodes",
      "operator": "IN",
      "expectedValue": "PLATFORM_ADMIN"
    }
  ]
}
```

#### 商家
```json
{
  "ruleCode": "MERCHANT_OWN_ACTIVITIES",
  "ruleName": "商家只能查看自己的活动",
  "conditions": [
    {
      "fieldName": "roleCodes", 
      "operator": "IN",
      "expectedValue": "MERCHANT"
    },
    {
      "fieldName": "userId",
      "operator": "EQUALS", 
      "expectedValue": "merchantId"
    }
  ]
}
```

#### 业务员（重点示例）
```json
{
  "ruleCode": "BUSINESS_OWN_ACTIVITIES_RUNNING",
  "ruleName": "业务员只能查看自己创建且已生效的活动",
  "conditions": [
    {
      "fieldName": "roleCodes",
      "operator": "IN", 
      "expectedValue": "BUSINESS"
    },
    {
      "fieldName": "userId",
      "operator": "EQUALS",
      "expectedValue": "createdBy"
    },
    {
      "fieldName": "status", 
      "operator": "EQUALS",
      "expectedValue": "RUNNING"
    },
    {
      "fieldName": "scenario",
      "operator": "EQUALS", 
      "expectedValue": "ACTIVITY_LIST_QUERY"
    }
  ]
}
```

## 使用示例

### 1. Controller层使用
```java
@GetMapping("/activities")
@DataPermission(resourceType = "PROMOTION_ACTIVITY", 
               operation = "READ", 
               scenario = "ACTIVITY_LIST_QUERY")
public ResponseEntity<List<PromotionActivity>> getActivities() {
    // 业务员在此场景下：只能查询自己创建的且已生效的活动
    return ResponseEntity.ok(promotionActivityService.findActivitiesForCurrentUser());
}

@GetMapping("/activities/{id}")
@DataPermission(resourceType = "PROMOTION_ACTIVITY", 
               operation = "READ", 
               scenario = "ACTIVITY_DETAIL_VIEW") 
public ResponseEntity<PromotionActivity> getActivity(@PathVariable Long id) {
    // 业务员在此场景下：可以查看自己创建的所有活动详情
    return ResponseEntity.ok(promotionActivityService.findActivityById(id));
}
```

### 2. Service层逻辑
```java
public List<PromotionActivity> findActivitiesForCurrentUser(String scenario) {
    var currentContext = userContextService.getCurrentUserContext();
    
    if (currentContext.getRoleCodes().contains("BUSINESS") && 
        "ACTIVITY_LIST_QUERY".equals(scenario)) {
        // 业务员在活动列表查询场景：只能查看自己创建的且已生效的活动
        return activityRepository.findByCreatedByAndStatus(
            currentContext.getUserId(), 
            PromotionActivity.ActivityStatus.RUNNING
        );
    } else if (currentContext.getRoleCodes().contains("BUSINESS")) {
        // 业务员在其他场景：可以查看自己创建的所有活动
        return activityRepository.findByCreatedBy(currentContext.getUserId());
    }
    // ... 其他角色逻辑
}
```

## 测试接口

### 1. 获取当前用户信息
```bash
GET /api/test/current-user
```

### 2. 测试活动列表权限（业务员只能看自己创建的已生效活动）
```bash
GET /api/test/activities/list
```

### 3. 测试活动详情权限（业务员可以看自己创建的所有活动）
```bash  
GET /api/test/activities/detail/{id}
```

### 4. 对比不同场景权限
```bash
GET /api/test/activities/scenarios
```

## 实际业务场景

### 场景1：活动列表查询
- **业务员**: 只能查询自己创建的且状态为"RUNNING"（已生效）的活动
- **商家**: 只能查询自己创建的活动
- **运营**: 只能查询本区域的活动  
- **平台管理员**: 可查询所有活动

### 场景2：活动详情查看
- **业务员**: 可以查看自己创建的所有活动详情（包括草稿、暂停等状态）
- **商家**: 可以查看自己创建的活动详情
- **运营**: 可以查看本区域的活动详情
- **平台管理员**: 可以查看所有活动详情

### 场景3：活动编辑
- **业务员**: 只能编辑自己创建的草稿或暂停状态的活动
- **商家**: 只能编辑自己创建的活动
- **运营**: 不能编辑活动
- **平台管理员**: 可以编辑所有活动

## 扩展新场景

### 1. 添加新场景
```java
// 1. 在PermissionScenario枚举中添加新场景
public enum PermissionScenario {
    // ... 现有场景
    ACTIVITY_EXPORT("活动导出"), // 新增
    ORDER_APPROVAL("订单审核");   // 新增
}
```

### 2. 配置权限规则
```sql
INSERT INTO permission_rule (rule_code, rule_name, dimension, priority, enabled) 
VALUES ('BUSINESS_EXPORT_OWN', '业务员只能导出自己的活动', 'USER', 5, true);

INSERT INTO rule_condition (rule_id, field_name, operator, expected_value, data_type) 
VALUES (rule_id, 'roleCodes', 'IN', 'BUSINESS', 'set'),
       (rule_id, 'scenario', 'EQUALS', 'ACTIVITY_EXPORT', 'string');
```

### 3. 使用权限注解
```java
@PostMapping("/export")
@DataPermission(resourceType = "PROMOTION_ACTIVITY", 
               operation = "READ", 
               scenario = "ACTIVITY_EXPORT")
public void exportActivities() {
    // 导出逻辑
}
```

## 优势

1. **灵活性**: 不同场景下同一角色可以有不同的权限
2. **可扩展**: 易于添加新的业务场景
3. **精确控制**: 支持多条件组合的精细化权限
4. **统一管理**: 权限规则集中配置，动态生效
5. **易维护**: 业务逻辑清晰，权限规则可热更新

这种设计特别适合中大型系统中复杂的权限控制需求。
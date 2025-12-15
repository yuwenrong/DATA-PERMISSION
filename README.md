# 数据权限控制系统

基于Spring Boot + EasyRules + DDD + MySQL的动态数据权限控制系统

## 系统特性

- **动态权限规则**: 基于EasyRules规则引擎，支持运行时动态配置权限规则
- **DDD架构**: 采用领域驱动设计，清晰的领域边界和业务逻辑
- **多维度权限**: 支持用户、角色、部门、区域等多维度权限控制
- **细粒度控制**: 支持方法级别的权限控制
- **自动SQL过滤**: 通过MyBatis拦截器自动添加数据过滤条件
- **灵活扩展**: 支持自定义权限维度和规则

## 技术栈

- Spring Boot 4.0.0
- EasyRules 4.1.0 (规则引擎)
- Spring Data JPA
- MySQL 8.0
- Spring Security
- Lombok
- Maven

## 项目结构

```
src/main/java/com/example/data_permission/
├── annotation/          # 权限注解
├── aspect/             # AOP切面
├── config/             # 配置类
├── controller/         # 控制器
├── domain/             # 领域模型
│   ├── business/       # 业务领域
│   ├── permission/     # 权限领域
│   └── user/          # 用户领域
├── engine/             # 规则引擎
│   ├── config/        # 引擎配置
│   └── rule/          # 具体规则
├── interceptor/        # 拦截器
├── service/           # 服务层
└── DataPermissionApplication.java
```

## 快速开始

### 1. 数据库准备

创建MySQL数据库：

```sql
CREATE DATABASE data_permission CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 配置数据库连接

修改 `application.properties` 中的数据库配置：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/data_permission?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. 启动应用

```bash
mvn spring-boot:run
```

### 4. 测试接口

#### 登录获取Token
```bash
curl -X POST "http://localhost:8080/api/auth/login?username=admin&password=admin123"
```

#### 查询促销活动（会应用数据权限）
```bash
curl -H "Authorization: Bearer mock-token-admin" "http://localhost:8080/api/promotion-activities"
```

## 业务场景示例

系统以电商促销中台为例，实现以下权限控制：

### 权限角色

1. **平台管理员 (PLATFORM_ADMIN)**
   - 可查看所有促销活动
   - 权限规则：角色 = 平台管理员

2. **商家 (MERCHANT)**  
   - 只能查看自己创建的活动
   - 权限规则：角色 = 商家 AND 用户ID = 商家ID

3. **运营 (OPERATOR)**
   - 只能查看本区域的活动
   - 权限规则：角色 = 运营 AND 用户区域 = 活动区域

## 权限规则配置

系统启动时会自动初始化以下权限规则：

| 规则代码 | 规则名称 | 权限维度 | 优先级 | 描述 |
|---------|---------|----------|--------|------|
| PLATFORM_ADMIN_ALL_ACCESS | 平台管理员全部访问权限 | ROLE | 1 | 平台管理员可查看所有活动 |
| MERCHANT_OWN_ACTIVITIES | 商家只能查看自己的活动 | USER | 2 | 商家只能查看自己创建的活动 |
| OPERATOR_REGION_ACTIVITIES | 运营只能查看本区域活动 | REGION | 3 | 运营只能查看所属区域活动 |

## 使用说明

### 1. 在Controller上使用权限注解

```java
@GetMapping
@DataPermission(resourceType = "PROMOTION_ACTIVITY", operation = "READ")
public ResponseEntity<List<PromotionActivity>> getActivities() {
    // 业务逻辑
}
```

### 2. 在Service中手动检查权限

```java
@Service
public class PromotionActivityService {
    
    public List<PromotionActivity> findActivities() {
        // 获取当前用户的权限过滤条件
        String filterCondition = permissionService.buildDataFilter(
            "PROMOTION_ACTIVITY", "READ");
        
        if (filterCondition != null) {
            return activityRepository.findByCustomCondition(filterCondition);
        }
        return activityRepository.findAll();
    }
}
```

### 3. 自定义权限规则

1. 在数据库中添加新的权限规则记录
2. 配置规则条件
3. 规则引擎会自动加载并执行新规则

## 扩展指南

### 添加新的权限维度

1. 在 `PermissionDimension` 枚举中添加新维度
2. 在 `DataPermissionContext` 中添加对应字段
3. 在 `getActualValue` 方法中添加字段映射逻辑

### 自定义规则评估逻辑

1. 创建新的规则类继承 `DataPermissionRule`
2. 实现 `evaluateCondition` 方法
3. 在规则引擎中注册新规则类型

## 注意事项

- 生产环境建议使用Redis等缓存权限规则结果
- 大数据量场景建议使用数据库级别的权限控制
- 定期清理过期的权限规则和配置

## 许可证

MIT License
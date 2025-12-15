package com.example.data_permission.config;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.valueobject.PermissionDimension;
import com.example.data_permission.domain.permission.valueobject.RuleCondition;
import com.example.data_permission.domain.permission.repository.PermissionRuleRepository;
import com.example.data_permission.domain.permission.repository.PromotionActivityRepository;
import com.example.data_permission.domain.user.entity.Role;
import com.example.data_permission.domain.user.entity.User;
import com.example.data_permission.domain.user.valueobject.UserStatus;
import com.example.data_permission.domain.permission.repository.UserRepository;
import com.example.data_permission.domain.user.repository.RoleRepository;
import com.example.data_permission.domain.business.entity.PromotionActivity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRuleRepository permissionRuleRepository;
    private final PromotionActivityRepository promotionActivityRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    public CommandLineRunner initData() {
        return args -> {
            log.info("开始初始化数据权限系统数据...");
            
            initUsers();
            initPermissionRules();
            initPromotionActivities();
            
            log.info("数据初始化完成");
        };
    }
    
    private void initUsers() {
        // 创建角色
        Role platformAdmin = new Role();
        platformAdmin.setRoleCode("PLATFORM_ADMIN");
        platformAdmin.setRoleName("平台管理员");
        platformAdmin.setDescription("系统平台管理员");
        platformAdmin.setPriority(1);
        platformAdmin.setEnabled(true);
        
        Role merchant = new Role();
        merchant.setRoleCode("MERCHANT");
        merchant.setRoleName("商家");
        merchant.setDescription("商家用户");
        merchant.setPriority(2);
        merchant.setEnabled(true);
        
        Role business = new Role();
        business.setRoleCode("BUSINESS");
        business.setRoleName("业务员");
        business.setDescription("业务人员");
        business.setPriority(3);
        business.setEnabled(true);
        
        Role operator = new Role();
        operator.setRoleCode("OPERATOR");
        operator.setRoleName("运营");
        operator.setDescription("运营人员");
        operator.setPriority(4);
        operator.setEnabled(true);
        
        roleRepository.saveAll(Arrays.asList(platformAdmin, merchant, business, operator));
        
        // 创建用户
        User adminUser = new User();
        adminUser.setUsername("admin");
        adminUser.setPassword(passwordEncoder.encode("admin123"));
        adminUser.setRealName("平台管理员");
        adminUser.setEmail("admin@example.com");
        adminUser.setRegionCode("ALL");
        adminUser.setStatus(UserStatus.ACTIVE);
        adminUser.setRoles(List.of(platformAdmin));
        
        User merchantUser = new User();
        merchantUser.setUsername("merchant1");
        merchantUser.setPassword(passwordEncoder.encode("merchant123"));
        merchantUser.setRealName("张三");
        merchantUser.setEmail("merchant1@example.com");
        merchantUser.setRegionCode("BEIJING");
        merchantUser.setDepartmentId(2L);
        merchantUser.setOrganizationId(1L);
        merchantUser.setStatus(UserStatus.ACTIVE);
        merchantUser.setRoles(List.of(merchant));
        
        User businessUser = new User();
        businessUser.setUsername("business1");
        businessUser.setPassword(passwordEncoder.encode("business123"));
        businessUser.setRealName("王五");
        businessUser.setEmail("business1@example.com");
        businessUser.setRegionCode("BEIJING");
        businessUser.setDepartmentId(4L);
        businessUser.setOrganizationId(1L);
        businessUser.setStatus(UserStatus.ACTIVE);
        businessUser.setRoles(List.of(business));
        
        User operatorUser = new User();
        operatorUser.setUsername("operator1");
        operatorUser.setPassword(passwordEncoder.encode("operator123"));
        operatorUser.setRealName("李四");
        operatorUser.setEmail("operator1@example.com");
        operatorUser.setRegionCode("BEIJING");
        operatorUser.setDepartmentId(3L);
        operatorUser.setOrganizationId(1L);
        operatorUser.setStatus(UserStatus.ACTIVE);
        operatorUser.setRoles(List.of(operator));
        
        userRepository.saveAll(Arrays.asList(adminUser, merchantUser, businessUser, operatorUser));
        
        log.info("用户数据初始化完成");
    }
    
    private void initPermissionRules() {
        List<PermissionRule> rules = new ArrayList<>();
        
        // 平台管理员规则 - 可以查看所有活动
        PermissionRule adminRule = new PermissionRule();
        adminRule.setRuleCode("PLATFORM_ADMIN_ALL_ACCESS");
        adminRule.setRuleName("平台管理员全部访问权限");
        adminRule.setDimension(PermissionDimension.ROLE);
        adminRule.setDescription("平台管理员可以查看所有促销活动");
        adminRule.setPriority(1);
        adminRule.setEnabled(true);
        
        List<RuleCondition> adminConditions = new ArrayList<>();
        RuleCondition adminCondition = new RuleCondition();
        adminCondition.setFieldName("roleCodes");
        adminCondition.setOperator(RuleCondition.ConditionOperator.IN);
        adminCondition.setExpectedValue("PLATFORM_ADMIN");
        adminCondition.setDataType("set");
        adminConditions.add(adminCondition);
        
        adminRule.setConditions(adminConditions);
        rules.add(adminRule);
        
        // 商家规则 - 只能查看自己的活动
        PermissionRule merchantRule = new PermissionRule();
        merchantRule.setRuleCode("MERCHANT_OWN_ACTIVITIES");
        merchantRule.setRuleName("商家只能查看自己的活动");
        merchantRule.setDimension(PermissionDimension.USER);
        merchantRule.setDescription("商家用户只能查看自己创建的促销活动");
        merchantRule.setPriority(2);
        merchantRule.setEnabled(true);
        
        List<RuleCondition> merchantConditions = new ArrayList<>();
        RuleCondition merchantRoleCondition = new RuleCondition();
        merchantRoleCondition.setFieldName("roleCodes");
        merchantRoleCondition.setOperator(RuleCondition.ConditionOperator.IN);
        merchantRoleCondition.setExpectedValue("MERCHANT");
        merchantRoleCondition.setDataType("set");
        merchantConditions.add(merchantRoleCondition);
        
        RuleCondition merchantUserCondition = new RuleCondition();
        merchantUserCondition.setFieldName("userId");
        merchantUserCondition.setOperator(RuleCondition.ConditionOperator.EQUALS);
        merchantUserCondition.setExpectedValue("merchantId");
        merchantUserCondition.setDataType("string");
        merchantConditions.add(merchantUserCondition);
        
        merchantRule.setConditions(merchantConditions);
        rules.add(merchantRule);
        
        // 业务员规则 - 只能查看自己创建的且已生效的活动
        PermissionRule businessRule = new PermissionRule();
        businessRule.setRuleCode("BUSINESS_OWN_ACTIVITIES_RUNNING");
        businessRule.setRuleName("业务员只能查看自己创建且已生效的活动");
        businessRule.setDimension(PermissionDimension.USER);
        businessRule.setDescription("业务员只能查看自己创建的且状态为已生效的活动");
        businessRule.setPriority(4);
        businessRule.setEnabled(true);
        
        List<RuleCondition> businessConditions = new ArrayList<>();
        RuleCondition businessRoleCondition = new RuleCondition();
        businessRoleCondition.setFieldName("roleCodes");
        businessRoleCondition.setOperator(RuleCondition.ConditionOperator.IN);
        businessRoleCondition.setExpectedValue("BUSINESS");
        businessRoleCondition.setDataType("set");
        businessConditions.add(businessRoleCondition);
        
        RuleCondition businessUserCondition = new RuleCondition();
        businessUserCondition.setFieldName("userId");
        businessUserCondition.setOperator(RuleCondition.ConditionOperator.EQUALS);
        businessUserCondition.setExpectedValue("createdBy");
        businessUserCondition.setDataType("string");
        businessConditions.add(businessUserCondition);
        
        RuleCondition statusCondition = new RuleCondition();
        statusCondition.setFieldName("status");
        statusCondition.setOperator(RuleCondition.ConditionOperator.EQUALS);
        statusCondition.setExpectedValue("RUNNING");
        statusCondition.setDataType("string");
        businessConditions.add(statusCondition);
        
        RuleCondition scenarioCondition = new RuleCondition();
        scenarioCondition.setFieldName("scenario");
        scenarioCondition.setOperator(RuleCondition.ConditionOperator.EQUALS);
        scenarioCondition.setExpectedValue("ACTIVITY_LIST_QUERY");
        scenarioCondition.setDataType("string");
        businessConditions.add(scenarioCondition);
        
        businessRule.setConditions(businessConditions);
        rules.add(businessRule);
        
        permissionRuleRepository.saveAll(rules);
        
        log.info("权限规则初始化完成");
    }
    
    private void initPromotionActivities() {
        // 为业务员创建一些测试活动
        PromotionActivity activity1 = new PromotionActivity();
        activity1.setActivityCode("ACT001");
        activity1.setActivityName("业务员创建的已生效活动");
        activity1.setDescription("业务员王五创建的促销活动，状态为进行中");
        activity1.setCreatedBy(4L); // 业务员用户ID
        activity1.setMerchantId(100L);
        activity1.setMerchantName("测试商家");
        activity1.setRegionCode("BEIJING");
        activity1.setStatus(PromotionActivity.ActivityStatus.RUNNING);
        activity1.setStartTime(java.time.LocalDateTime.now().minusDays(1));
        activity1.setEndTime(java.time.LocalDateTime.now().plusDays(30));
        
        PromotionActivity activity2 = new PromotionActivity();
        activity2.setActivityCode("ACT002");
        activity2.setActivityName("业务员创建的草稿活动");
        activity2.setDescription("业务员王五创建的促销活动，状态为草稿");
        activity2.setCreatedBy(4L); // 业务员用户ID
        activity2.setMerchantId(101L);
        activity2.setMerchantName("测试商家2");
        activity2.setRegionCode("BEIJING");
        activity2.setStatus(PromotionActivity.ActivityStatus.DRAFT);
        
        PromotionActivity activity3 = new PromotionActivity();
        activity3.setActivityCode("ACT003");
        activity3.setActivityName("其他商家创建的活动");
        activity3.setDescription("其他商家创建的促销活动");
        activity3.setCreatedBy(2L); // 商家用户ID
        activity3.setMerchantId(200L);
        activity3.setMerchantName("其他商家");
        activity3.setRegionCode("BEIJING");
        activity3.setStatus(PromotionActivity.ActivityStatus.RUNNING);
        
        promotionActivityRepository.saveAll(Arrays.asList(activity1, activity2, activity3));
        
        log.info("测试活动数据初始化完成");
    }
}
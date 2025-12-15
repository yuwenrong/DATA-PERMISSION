package com.example.data_permission.config;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.valueobject.PermissionDimension;
import com.example.data_permission.domain.permission.valueobject.RuleCondition;
import com.example.data_permission.domain.permission.repository.PermissionRuleRepository;
import com.example.data_permission.domain.user.entity.Role;
import com.example.data_permission.domain.user.entity.User;
import com.example.data_permission.domain.user.valueobject.UserStatus;
import com.example.data_permission.domain.permission.repository.UserRepository;
import com.example.data_permission.domain.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    public CommandLineRunner initData() {
        return args -> {
            log.info("开始初始化数据权限系统数据...");
            
            initUsers();
            initPermissionRules();
            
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
        
        Role operator = new Role();
        operator.setRoleCode("OPERATOR");
        operator.setRoleName("运营");
        operator.setDescription("运营人员");
        operator.setPriority(3);
        operator.setEnabled(true);
        
        roleRepository.saveAll(Arrays.asList(platformAdmin, merchant, operator));
        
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
        
        userRepository.saveAll(Arrays.asList(adminUser, merchantUser, operatorUser));
        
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
        
        // 运营规则 - 只能查看本区域的活动
        PermissionRule operatorRule = new PermissionRule();
        operatorRule.setRuleCode("OPERATOR_REGION_ACTIVITIES");
        operatorRule.setRuleName("运营只能查看本区域活动");
        operatorRule.setDimension(PermissionDimension.REGION);
        operatorRule.setDescription("运营人员只能查看所属区域的促销活动");
        operatorRule.setPriority(3);
        operatorRule.setEnabled(true);
        
        List<RuleCondition> operatorConditions = new ArrayList<>();
        RuleCondition operatorRoleCondition = new RuleCondition();
        operatorRoleCondition.setFieldName("roleCodes");
        operatorRoleCondition.setOperator(RuleCondition.ConditionOperator.IN);
        operatorRoleCondition.setExpectedValue("OPERATOR");
        operatorRoleCondition.setDataType("set");
        operatorConditions.add(operatorRoleCondition);
        
        RuleCondition operatorRegionCondition = new RuleCondition();
        operatorRegionCondition.setFieldName("regionCode");
        operatorRegionCondition.setOperator(RuleCondition.ConditionOperator.EQUALS);
        operatorRegionCondition.setExpectedValue("regionCode");
        operatorRegionCondition.setDataType("string");
        operatorConditions.add(operatorRegionCondition);
        
        operatorRule.setConditions(operatorConditions);
        rules.add(operatorRule);
        
        permissionRuleRepository.saveAll(rules);
        
        log.info("权限规则初始化完成");
    }
}
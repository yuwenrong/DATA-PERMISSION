package com.example.data_permission.engine;

import com.example.data_permission.domain.permission.entity.PermissionRule;
import com.example.data_permission.domain.permission.valueobject.DataPermissionContext;
import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.engine.rule.DataPermissionRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.jeasy.rules.core.RulesEngineParameters;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionRuleEngine {
    
    private final RulesEngine rulesEngine;
    
    public PermissionRuleEngine() {
        RulesEngineParameters parameters = new RulesEngineParameters()
                .skipOnFirstAppliedRule(false)
                .skipOnFirstFailedRule(false)
                .skipOnFirstNonTriggeredRule(false)
                .priorityThreshold(100);
        this.rulesEngine = new DefaultRulesEngine(parameters);
    }
    
    public PermissionResult executeRules(List<PermissionRule> permissionRules, DataPermissionContext context) {
        log.info("开始执行权限规则，规则数量: {}, 用户ID: {}", permissionRules.size(), context.getUserId());
        
        Facts facts = new Facts();
        facts.put("context", context);
        facts.put("result", new PermissionResult());
        
        Rules rules = new Rules();
        permissionRules.stream()
                .filter(PermissionRule::getEnabled)
                .sorted((r1, r2) -> r1.getPriority().compareTo(r2.getPriority()))
                .forEach(permissionRule -> {
                    DataPermissionRule rule = new DataPermissionRule(permissionRule);
                    rules.register(rule);
                });
        
        rulesEngine.fire(rules, facts);
        
        PermissionResult result = facts.get("result");
        log.info("权限规则执行完成，用户ID: {}, 是否有权限: {}", 
                context.getUserId(), result.hasDataAccess());
        
        return result;
    }
    
    public PermissionResult executeRule(PermissionRule permissionRule, DataPermissionContext context) {
        return executeRules(List.of(permissionRule), context);
    }
}
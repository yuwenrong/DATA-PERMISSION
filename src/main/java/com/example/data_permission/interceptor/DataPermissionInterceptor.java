package com.example.data_permission.interceptor;

import com.example.data_permission.domain.permission.valueobject.PermissionResult;
import com.example.data_permission.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Slf4j
@Component
@Intercepts({
    @Signature(
        type = Executor.class,
        method = "query",
        args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}
    ),
    @Signature(
        type = Executor.class,
        method = "update",
        args = {MappedStatement.class, Object.class}
    )
})
@RequiredArgsConstructor
public class DataPermissionInterceptor implements Interceptor {
    
    private final PermissionService permissionService;
    
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        MappedStatement mappedStatement = (MappedStatement) invocation.getArgs()[0];
        Object parameter = invocation.getArgs()[1];
        
        String id = mappedStatement.getId();
        String resourceType = extractResourceType(id);
        
        if (shouldApplyPermission(resourceType)) {
            PermissionResult result = permissionService.evaluatePermission(resourceType, "READ");
            
            if (result.hasDataAccess()) {
                String filterCondition = result.getCombinedFilterCondition();
                if (filterCondition != null && !filterCondition.trim().isEmpty()) {
                    BoundSql boundSql = mappedStatement.getBoundSql(parameter);
                    String originalSql = boundSql.getSql();
                    String modifiedSql = appendDataPermissionFilter(originalSql, filterCondition);
                    
                    log.info("应用MyBatis数据权限过滤，原始SQL: {}, 过滤条件: {}", 
                            originalSql, filterCondition);
                    
                    BoundSql newBoundSql = copyFromBoundSql(mappedStatement, boundSql, modifiedSql);
                    MappedStatement newMappedStatement = copyFromMappedStatement(mappedStatement, newBoundSql);
                    invocation.getArgs()[0] = newMappedStatement;
                }
            } else {
                throw new SecurityException("无数据访问权限: " + resourceType);
            }
        }
        
        return invocation.proceed();
    }
    
    private boolean shouldApplyPermission(String resourceType) {
        return resourceType != null && 
               (resourceType.contains("Activity") || 
                resourceType.contains("promotion") || 
                resourceType.contains("order"));
    }
    
    private String extractResourceType(String mappedStatementId) {
        String[] parts = mappedStatementId.split("\\.");
        return parts.length > 1 ? parts[parts.length - 2] : mappedStatementId;
    }
    
    private String appendDataPermissionFilter(String originalSql, String filterCondition) {
        if (originalSql.toUpperCase().contains("WHERE")) {
            return originalSql + " AND " + filterCondition;
        } else {
            return originalSql + " WHERE " + filterCondition;
        }
    }
    
    private BoundSql copyFromBoundSql(MappedStatement mappedStatement, BoundSql boundSql, String sql) {
        BoundSql newBoundSql = new BoundSql(
                mappedStatement.getConfiguration(), 
                sql, 
                boundSql.getParameterMappings(), 
                boundSql.getParameterObject()
        );
        for (String parameterName : boundSql.getParameterNames()) {
            newBoundSql.setAdditionalParameter(parameterName, boundSql.getAdditionalParameter(parameterName));
        }
        return newBoundSql;
    }
    
    private MappedStatement copyFromMappedStatement(MappedStatement mappedStatement, BoundSql newBoundSql) {
        return new MappedStatement.Builder(
                mappedStatement.getConfiguration(),
                mappedStatement.getId(),
                newBoundSql,
                mappedStatement.getSqlCommandType()
        ).resource(mappedStatement.getResource())
         .fetchSize(mappedStatement.getFetchSize())
         .timeout(mappedStatement.getTimeout())
         .statementType(mappedStatement.getStatementType())
         .keyGenerator(mappedStatement.getKeyGenerator())
         .keyProperty(mappedStatement.getKeyProperties())
         .databaseId(mappedStatement.getDatabaseId())
         .lang(mappedStatement.getLang())
         .resultOrdered(mappedStatement.isResultOrdered())
         .resultSets(mappedStatement.getResultSets())
         .resultMaps(mappedStatement.getResultMaps())
         .resultSetType(mappedStatement.getResultSetType())
         .flushCacheRequired(mappedStatement.isFlushCacheRequired())
         .useCache(mappedStatement.isUseCache())
         .cache(mappedStatement.getCache())
         .build();
    }
    
    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }
    
    @Override
    public void setProperties(Properties properties) {
        
    }
}
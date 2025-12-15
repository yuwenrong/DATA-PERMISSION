package com.example.data_permission.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataPermission {
    
    String resourceType() default "";
    
    String operation() default "READ";
    
    String scenario() default "";
    
    String fieldName() default "";
    
    boolean enabled() default true;
}
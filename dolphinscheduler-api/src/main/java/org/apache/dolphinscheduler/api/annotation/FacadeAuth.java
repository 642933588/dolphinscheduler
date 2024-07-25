package org.apache.dolphinscheduler.api.annotation;

import java.lang.annotation.*;

/**
 * 内部认证注解
 *
 * @author ruoyi
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FacadeAuth
{
    /**
     * 是否校验用户信息
     */
    boolean isUser() default false;
}

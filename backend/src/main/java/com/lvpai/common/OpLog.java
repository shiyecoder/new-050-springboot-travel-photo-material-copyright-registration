package com.lvpai.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解（需求 4.3 sys_operation_log / 第 6 节「关键写操作入日志」）。
 * 由 OperationLogAspect 统一拦截，标注在 Controller 写方法上。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OpLog {

    /** 模块名 */
    String module();

    /** 操作描述 */
    String action();
}

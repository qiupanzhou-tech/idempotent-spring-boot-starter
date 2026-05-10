package com.zqp.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    // 过期时间（秒）
    int expire() default 5;
    // 提示信息
    String msg() default "请勿重复提交";
    // 是否启用Token令牌模式
    boolean needToken() default false;
}
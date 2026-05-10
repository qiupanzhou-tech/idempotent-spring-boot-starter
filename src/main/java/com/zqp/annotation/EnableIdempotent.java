package com.zqp.annotation;

import com.zqp.config.IdempotentAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(IdempotentAutoConfiguration.class)
public @interface EnableIdempotent {
}

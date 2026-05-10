package com.zqp;

import com.zqp.annotation.EnableIdempotent;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableIdempotent
public class IdempotentPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdempotentPlatformApplication.class, args);
    }
}
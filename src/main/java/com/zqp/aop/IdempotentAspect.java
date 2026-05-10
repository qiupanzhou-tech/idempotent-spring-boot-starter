package com.zqp.aop;

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.zqp.annotation.Idempotent;
import com.zqp.config.IdempotentProperties;
import com.zqp.util.IdempotentTokenUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.concurrent.TimeUnit;

@Aspect
public class IdempotentAspect {

    private final StringRedisTemplate stringRedisTemplate;
    private final IdempotentTokenUtil idempotentTokenUtil;
    private final IdempotentProperties properties;

    public IdempotentAspect(StringRedisTemplate stringRedisTemplate,
                            IdempotentTokenUtil idempotentTokenUtil,
                            IdempotentProperties properties) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.idempotentTokenUtil = idempotentTokenUtil;
        this.properties = properties;
    }

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint point, Idempotent idempotent) throws Throwable {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new RuntimeException("无法获取请求上下文");
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();

        if (idempotent.needToken()) {
            String token = request.getHeader("idempotent-token");
            if (!idempotentTokenUtil.checkToken(token)) {
                throw new RuntimeException(idempotent.msg());
            }
            return point.proceed();
        }

        String userId = getUserId(request);
        String path = request.getRequestURI();
        String paramHash = DigestUtil.md5Hex(JSON.toJSONString(point.getArgs()));
        String key = properties.getKeyPrefix() + ":" + userId + ":" + path + ":" + paramHash;

        Boolean flag = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, "1", idempotent.expire(), TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(flag)) {
            throw new RuntimeException(idempotent.msg());
        }
        return point.proceed();
    }

    private String getUserId(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj != null) {
            return userIdObj.toString();
        }

        String userId = request.getHeader("user-id");

        if (userId == null || userId.isEmpty()) {
            Object sessionUserId = request.getSession().getAttribute("userId");
            if (sessionUserId != null) {
                userId = sessionUserId.toString();
            }
        }

        if (userId == null || userId.isEmpty()) {
            userId = getIpAddr(request);
        }

        return userId;
    }

    private String getIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}

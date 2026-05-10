package com.zqp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "idempotent")
public class IdempotentProperties {

    /** Redis Key 前缀 */
    private String keyPrefix = "idempotent";

    /** Token 模式过期时间（分钟） */
    private int tokenExpireMinutes = 1;

    /** 参数哈希模式默认过期时间（秒） */
    private int defaultExpireSeconds = 5;

    /** 默认防重提示信息 */
    private String defaultMsg = "请勿重复提交";

    public String getKeyPrefix() { return keyPrefix; }
    public void setKeyPrefix(String keyPrefix) { this.keyPrefix = keyPrefix; }
    public int getTokenExpireMinutes() { return tokenExpireMinutes; }
    public void setTokenExpireMinutes(int tokenExpireMinutes) { this.tokenExpireMinutes = tokenExpireMinutes; }
    public int getDefaultExpireSeconds() { return defaultExpireSeconds; }
    public void setDefaultExpireSeconds(int defaultExpireSeconds) { this.defaultExpireSeconds = defaultExpireSeconds; }
    public String getDefaultMsg() { return defaultMsg; }
    public void setDefaultMsg(String defaultMsg) { this.defaultMsg = defaultMsg; }
}

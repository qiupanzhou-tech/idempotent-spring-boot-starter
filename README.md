# 接口幂等防重复提交通用组件 (Idempotent Spring Boot Starter)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen)](https://spring.io/)
[![Java](https://img.shields.io/badge/Java-17-blue)](https://openjdk.org/)

基于 **AOP + Redis + 自定义注解** 的轻量化接口防重组件，支持 **Token 令牌模式** 和 **参数哈希模式** 两种幂等策略，通过 `@Idempotent` 注解零侵入接入，可集成至任意 SpringBoot 3.x 项目。

---

## 两种幂等策略

| 维度 | Token 模式 | 参数哈希模式 |
|------|-----------|-------------|
| **判重依据** | Token 是否已被消费 | `userId+path+paramsMD5` 是否已存在于 Redis |
| **Redis 操作** | `hasKey` + `delete`（check-and-delete） | `SETNX`（set-if-not-exists） |
| **客户端配合** | 需要先 GET `/token/get` 获取 Token | 无需配合，直接提交 |
| **适用场景** | 表单提交、支付确认、订单创建 | API 防重、第三方回调、消息队列消费 |
| **安全性** | 高（无 Token 无法提交） | 中（依赖参数完全相同） |

---

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.zqp</groupId>
    <artifactId>idempotent-platform</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. 配置 application.yml

```yaml
idempotent:
  key-prefix: idempotent
  token-expire-minutes: 1      # Token 有效期（分钟）
  default-expire-seconds: 5     # 参数哈希模式防重窗口（秒）
  default-msg: "请勿重复提交"
```

### 3. 在启动类启用

```java
@SpringBootApplication
@EnableIdempotent
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 4. 在接口上添加 @Idempotent

```java
// 参数哈希模式（默认）—— 5 秒内相同用户+相同路径+相同参数会被拦截
@PostMapping("/submit")
@Idempotent(expire = 5, msg = "请勿重复提交！")
public Result<String> submit() {
    return Result.success("提交成功");
}

// Token 模式 —— 需要先获取 Token
@PostMapping("/pay")
@Idempotent(needToken = true, msg = "订单请勿重复支付！")
public Result<String> pay() {
    return Result.success("支付成功");
}
```

---

## 执行流程

### Token 模式

```
Client                         Server                          Redis
  │──GET /token/get────────────▶│──SET token:uuid (TTL 60s)──▶│
  │◀──{token:"abc123"}────────│                               │
  │──POST /pay────────────────▶│                               │
  │  Header: idempotent-token  │──hasKey(token)──────────────▶│
  │                             │◀──true─────────────────────│
  │                             │──delete(token)─────────────▶│
  │                             │──业务执行───────────────────│
  │◀──200 支付成功─────────────│                               │
  │                             │                               │
  │──POST /pay (重复)──────────▶│                               │
  │  Header: idempotent-token  │──hasKey(token)──────────────▶│
  │                             │◀──false (已被删除)─────────│
  │◀──500 "订单请勿重复支付"───│                               │
```

### 参数哈希模式

```
Client                         Aspect                              Redis
  │──POST /submit──────────────▶│                                    │
  │  Body: {name:"张三"}        │ ① userId = "user:123"             │
  │                             │ ② path  = "/submit"               │
  │                             │ ③ hash  = MD5(args)               │
  │                             │ ④ key   = "idempotent:user:123    │
  │                             │           :/submit:3f8c9d2a..."   │
  │                             │⑤ SETNX key 1 EX 5────────────────▶│
  │                             │◀── 1 (成功，首次请求)────────────│
  │                             │⑥ 执行业务方法                      │
  │◀──200 提交成功────────────│                                    │
  │                             │                                    │
  │──POST /submit (重复)───────▶│                                    │
  │                             │ ①②③④ 生成相同 Key                │
  │                             │⑤ SETNX key 1 EX 5────────────────▶│
  │                             │◀── 0 (失败，Key 已存在)──────────│
  │◀──500 "请勿重复提交"───────│                                    │
```

---

## 多级身份识别

组件自动适配已登录用户与游客：

```
getUserId(request)
  ├── request.getAttribute("userId")     ← JWT 拦截器注入
  ├── request.getHeader("user-id")       ← 直接取请求头
  ├── request.getSession().getAttribute  ← Session 兜底
  └── getIpAddr(request)                 ← 游客 IP（x-forwarded-for → remoteAddr）
```

---

## 项目结构

```
src/main/java/com/zqp/
├── annotation/
│   ├── Idempotent.java           # @Idempotent 防重注解
│   └── EnableIdempotent.java     # @EnableIdempotent 启用注解
├── aop/
│   └── IdempotentAspect.java     # 核心 AOP 切面
├── config/
│   ├── IdempotentAutoConfiguration.java  # SPI 自动装配
│   ├── IdempotentProperties.java         # @ConfigurationProperties
│   ├── CorsConfig.java                   # 跨域配置
│   └── WebConfig.java                    # 拦截器注册
├── controller/
│   ├── TestController.java       # 防重测试接口
│   └── TokenController.java      # Token 签发接口
├── entity/
│   └── Result.java               # 统一响应
├── exception/
│   └── GlobalExceptionHandler.java  # 全局异常处理
├── interceptor/
│   └── JwtInterceptor.java       # JWT 认证拦截器
└── util/
    ├── IdempotentTokenUtil.java  # Token 创建与校验
    └── JwtUtil.java              # JWT 工具类
```

---

## 作为 Starter 集成到其他项目

本项目已通过 SPI 机制实现自动装配，其他项目引入依赖后：

1. **自动装配**：`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册了 `IdempotentAutoConfiguration`
2. **显式启用**：在启动类添加 `@EnableIdempotent`
3. **配置覆盖**：在 `application.yml` 中按需覆盖 `idempotent.*` 配置项
4. **零代码侵入**：只需在需要防重的接口方法上添加 `@Idempotent` 注解

---

## 配置参考

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `idempotent.key-prefix` | idempotent | Redis Key 前缀 |
| `idempotent.token-expire-minutes` | 1 | Token 有效期（分钟） |
| `idempotent.default-expire-seconds` | 5 | 参数哈希模式防重窗口（秒） |
| `idempotent.default-msg` | 请勿重复提交 | 默认拦截提示信息 |

---

## 环境要求

- JDK 17+
- Spring Boot 3.1+
- Redis

---

## 测试

浏览器打开 `http://localhost:8080/idempotent-test.html` 可进行可视化测试。

```bash
# Token 模式测试
curl http://localhost:8080/token/get              # 获取 Token
curl -X POST http://localhost:8080/test/submit \  # 带 Token 提交
  -H "idempotent-token: {your-token}"

# 参数哈希模式测试（修改 @Idempotent 为 needToken=false 后）
curl -X POST http://localhost:8080/test/submit    # 5 秒内重复请求会被拦截
```

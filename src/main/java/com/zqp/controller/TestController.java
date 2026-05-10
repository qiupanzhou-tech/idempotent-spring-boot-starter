package com.zqp.controller;

import com.zqp.annotation.Idempotent;
import com.zqp.entity.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

@RequestMapping("/test")
public class TestController {

    /**
     * 测试防重复提交接口
     * expire = 5：5秒内重复提交会被拦截
     */
   /* @PostMapping("/submit")
    @Idempotent(expire = 5, msg = "请勿重复提交，请稍后再试！")
   *//* public Result testSubmit() {
        // 模拟业务逻辑
        return Result.success("提交成功！");
    }*/

    @PostMapping("/submit")
// 加上 needToken = true 启用令牌幂等
    @Idempotent(expire = 5, msg = "请勿重复提交，请稍后再试！", needToken = true)
    public Result<String> testSubmit() {
        return Result.success("提交成功！");
    }

}
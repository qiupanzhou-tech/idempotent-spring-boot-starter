package com.zqp.controller;

import com.zqp.util.IdempotentTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/token")
public class TokenController {

    @Autowired
    private IdempotentTokenUtil idempotentTokenUtil;

    @GetMapping("/get")
    public Map<String, String> getToken() {
        Map<String, String> res = new HashMap<>();
        res.put("token", idempotentTokenUtil.createToken());
        return res;
    }
}
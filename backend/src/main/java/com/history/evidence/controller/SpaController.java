package com.history.evidence.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 单页应用路由转发：把前端 Vue Router 的深链接统一交给 index.html 处理，
 * 避免刷新 /events/1、/admin/users 等地址时出现 404。
 */
@Controller
public class SpaController {

    @GetMapping({
            "/",
            "/events", "/events/**",
            "/chain/**",
            "/upload",
            "/verify",
            "/publish",
            "/login",
            "/profile",
            "/admin", "/admin/**"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}

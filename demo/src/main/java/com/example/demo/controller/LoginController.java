package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller  // บอกว่านี่คือ Controller
public class LoginController {

    // URL: /login
    @GetMapping("/login")
    public String login() {
        return "login";  // return ชื่อไฟล์ HTML (ไม่ต้องใส่ .html)
    }

    // URL: /home
    @GetMapping("/home")
    public String home() {
        return "home";  // return home.html
    }
}
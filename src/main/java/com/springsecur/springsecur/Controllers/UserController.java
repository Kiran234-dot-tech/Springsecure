package com.springsecur.springsecur.Controllers;

import com.springsecur.springsecur.Model.Users;
import com.springsecur.springsecur.Serivce.UserSerivce;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    @Autowired
    private UserSerivce serivce;

    @PostMapping("/register")
    public Users register(@RequestBody Users user){
        return serivce.register(user);
    }
    @PostMapping("/login")
    public String login(@RequestBody Users user){
        return serivce.verify(user);
    }
}

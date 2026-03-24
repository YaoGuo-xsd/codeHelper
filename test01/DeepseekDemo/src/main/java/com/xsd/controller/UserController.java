package com.xsd.controller;

import com.xsd.pojo.Result;
import com.xsd.pojo.User;
import com.xsd.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 注册
     * 前端传递数据
     * {
     *     "username": " ",
     *     "password": " "
     * }
     */
    @PostMapping("/register")
    public Result addUser(@RequestBody User user){
        userService.add(user);
        return Result.success();
    }

    /**
     * 登录
     *  * 前端传递数据
     * {
     *     "username": " ",
     *     "password": " "
     * }
     */
    @PostMapping("/login")
    public Result login(@RequestBody User user){
        User e = userService.findLogin(user);
        if(e!=null){
            return Result.success();
        }else{
            return Result.error("用户名或密码错误");
        }
    }

}

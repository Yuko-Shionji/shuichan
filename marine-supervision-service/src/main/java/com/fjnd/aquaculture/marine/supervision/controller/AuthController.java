package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.User;
import com.fjnd.aquaculture.marine.supervision.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@Api(tags = "认证管理")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        Map<String, Object> result = userService.login(username, password);
        if ((Boolean) result.get("success")) {
            return Result.success("登录成功", result);
        } else {
            return Result.fail((String) result.get("message"));
        }
    }

    /**
     * 获取当前用户信息
     */
    @ApiOperation("获取当前用户信息")
    @GetMapping("/user-info")
    public Result<User> getUserInfo(@RequestParam Long userId) {
        User user = userService.getUserInfo(userId);
        if (user != null) {
            // 不返回密码
            user.setPassword(null);
            return Result.success("获取成功", user);
        } else {
            return Result.fail("用户不存在");
        }
    }

    /**
     * 更新用户密码
     */
    @ApiOperation("更新用户密码")
    @PostMapping("/update-password")
    public Result<Boolean> updatePassword(@RequestBody Map<String, Object> passwordData) {
        Long userId = Long.valueOf(passwordData.get("userId").toString());
        String oldPassword = (String) passwordData.get("oldPassword");
        String newPassword = (String) passwordData.get("newPassword");

        boolean success = userService.updatePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码更新成功", true);
        } else {
            return Result.fail("密码更新失败，旧密码错误");
        }
    }
}
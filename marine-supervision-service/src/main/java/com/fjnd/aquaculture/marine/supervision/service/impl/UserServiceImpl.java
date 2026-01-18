package com.fjnd.aquaculture.marine.supervision.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fjnd.aquaculture.marine.supervision.entity.User;
import com.fjnd.aquaculture.marine.supervision.mapper.UserMapper;
import com.fjnd.aquaculture.marine.supervision.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.HashMap;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 查询用户
            User user = baseMapper.selectByUsername(username);

            if (user == null) {
                result.put("success", false);
                result.put("message", "用户名不存在");
                return result;
            }

            // 检查用户状态
            if (user.getStatus() == 0) {
                result.put("success", false);
                result.put("message", "用户已禁用");
                return result;
            }

            // 简单的密码验证（实际项目中应使用密码加密）
            if (!password.equals(user.getPassword())) {
                result.put("success", false);
                result.put("message", "密码错误");
                return result;
            }

            // 登录成功，生成token（实际项目中应使用JWT等安全方式）
            String token = "fake-token-" + user.getId() + "-" + System.currentTimeMillis();

            // 构建返回结果
            result.put("success", true);
            result.put("token", token);
            result.put("userInfo", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "realName", user.getRealName(),
                    "role", user.getRole(),
                    "phone", user.getPhone(),
                    "email", user.getEmail()
            ));
            result.put("message", "登录成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "登录失败：" + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public User getUserInfo(Long userId) {
        return baseMapper.selectById(userId);
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        // 验证旧密码
        if (!oldPassword.equals(user.getPassword())) {
            return false;
        }

        // 更新密码
        user.setPassword(newPassword);
        return baseMapper.updateById(user) > 0;
    }
}
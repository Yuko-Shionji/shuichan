package com.fjnd.aquaculture.marine.supervision.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fjnd.aquaculture.marine.supervision.entity.User;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果，包含token和用户信息
     */
    Map<String, Object> login(String username, String password);

    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserInfo(Long userId);

    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 更新结果
     */
    boolean updatePassword(Long userId, String oldPassword, String newPassword);
}
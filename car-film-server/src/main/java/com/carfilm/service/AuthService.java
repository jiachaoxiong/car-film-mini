package com.carfilm.service;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carfilm.dto.WechatLoginDTO;
import com.carfilm.entity.User;
import com.carfilm.mapper.UserMapper;
import com.carfilm.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final WechatService wechatService;
    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;

    /**
     * 微信登录
     */
    public Map<String, Object> wechatLogin(WechatLoginDTO dto) {
        // 1. 调用微信接口换取 openid
        WechatService.WechatSession session = wechatService.code2Session(dto.getCode());

        // 2. 查找或创建用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, session.getOpenid()));

        if (user == null) {
            user = new User();
            user.setOpenid(session.getOpenid());
            user.setSessionKey(SecureUtil.aes(
                    "carfilm-aes-key9".getBytes()).encryptHex(session.getSessionKey()));
            // 微信新版隐私协议下，nickname/avatarUrl 可能为空
            user.setNickname(dto.getNickname() != null ? dto.getNickname() : "用户");
            user.setAvatarUrl(dto.getAvatarUrl() != null ? dto.getAvatarUrl() : "");
            userMapper.insert(user);
        } else {
            user.setSessionKey(SecureUtil.aes(
                    "carfilm-aes-key9".getBytes()).encryptHex(session.getSessionKey()));
            if (dto.getNickname() != null) user.setNickname(dto.getNickname());
            if (dto.getAvatarUrl() != null) user.setAvatarUrl(dto.getAvatarUrl());
            userMapper.updateById(user);
        }

        // 3. 生成 JWT
        String token = jwtUtils.generateToken(user.getId(), user.getOpenid());

        // 4. 返回
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", buildUserInfo(user));
        return result;
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("nickname", user.getNickname());
        info.put("avatarUrl", user.getAvatarUrl());
        info.put("phone", user.getPhone());
        info.put("isAdmin", user.getIsAdmin());
        return info;
    }
}

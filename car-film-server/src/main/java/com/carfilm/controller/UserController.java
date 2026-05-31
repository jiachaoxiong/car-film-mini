package com.carfilm.controller;

import com.carfilm.common.Result;
import com.carfilm.entity.User;
import com.carfilm.mapper.UserMapper;
import com.carfilm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    @GetMapping("/me")
    public Result<?> me() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            return Result.unauthorized();
        }
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("nickname", user.getNickname());
        info.put("avatarUrl", user.getAvatarUrl());
        info.put("phone", user.getPhone());
        info.put("isAdmin", user.getIsAdmin());
        info.put("createdAt", user.getCreatedAt());
        return Result.ok(info);
    }

    @PutMapping("/me")
    public Result<?> update(@RequestBody Map<String, Object> body) {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            return Result.unauthorized();
        }
        if (body.containsKey("nickname")) user.setNickname((String) body.get("nickname"));
        if (body.containsKey("avatarUrl")) user.setAvatarUrl((String) body.get("avatarUrl"));
        if (body.containsKey("phone")) user.setPhone((String) body.get("phone"));
        userMapper.updateById(user);
        return Result.ok();
    }
}

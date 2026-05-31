package com.carfilm.controller;

import com.carfilm.common.Result;
import com.carfilm.dto.WechatLoginDTO;
import com.carfilm.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody WechatLoginDTO dto) {
        return Result.ok(authService.wechatLogin(dto));
    }
}

package org.ch.zackblog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ch.zackblog.dto.LoginDTO;
import org.ch.zackblog.dto.RegisterDTO;
import org.ch.zackblog.dto.UpdateUserDTO;
import org.ch.zackblog.service.UserService;
import org.ch.zackblog.vo.LoginVO;
import org.ch.zackblog.vo.UserVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    //注册
    @PostMapping("/register")
    public Map<String, Object> register(
            @Valid @RequestBody
            RegisterDTO dto) {

        userService.register(dto);

        return Map.of(
                "code", 200,
                "msg", "注册成功"
        );
    }
    //登录
    @PostMapping("/login")
    public LoginVO login(
            @Valid @RequestBody
            LoginDTO dto) {

        return userService.login(dto);
    }

    //查询当前用户信息
    @GetMapping("/me")
    public UserVO getUserInfo(
            @AuthenticationPrincipal Long userId) {
        // 1.根据用户ID查询用户信息
        UserVO userVO = userService.getUserInfo(userId);
        return userVO;
    }

    //更新用户信息
    @PutMapping("/me")
    public Map<String, Object> updateUserInfo(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody
            UpdateUserDTO dto) {

        userService.updateUserInfo(userId, dto);
        return Map.of(
                "code", 200,
                "msg", "个人资料更新成功"
        );
    }
}

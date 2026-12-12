package com.zhixue.controller;

import com.zhixue.common.Result;
import com.zhixue.dto.auth.UserVO;
import com.zhixue.dto.user.ChangePasswordRequest;
import com.zhixue.dto.user.UpdateProfileRequest;
import com.zhixue.dto.user.UserMeVO;
import com.zhixue.security.UserContext;
import com.zhixue.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口：个人资料读写、修改密码。
 */
@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<UserMeVO> getMe() {
        return Result.ok(userService.getMe(UserContext.require()));
    }

    @PutMapping
    public Result<UserVO> updateProfile(@RequestBody UpdateProfileRequest req) {
        return Result.ok(userService.updateProfile(UserContext.require(), req));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(UserContext.require(), req);
        return Result.ok();
    }
}

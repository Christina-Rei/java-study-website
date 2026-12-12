package com.zhixue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhixue.common.BizException;
import com.zhixue.common.ErrorCode;
import com.zhixue.dto.auth.LoginRequest;
import com.zhixue.dto.auth.RegisterRequest;
import com.zhixue.dto.auth.TokenResponse;
import com.zhixue.dto.auth.UserVO;
import com.zhixue.entity.User;
import com.zhixue.mapper.UserMapper;
import com.zhixue.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务：注册、登录、签发 Token。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public TokenResponse register(RegisterRequest req) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (count != null && count > 0) {
            throw new BizException(ErrorCode.USERNAME_EXISTS);
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname((req.getNickname() == null || req.getNickname().isBlank()) ? req.getUsername() : req.getNickname());
        user.setEmail(req.getEmail());
        user.setStatus(1);
        userMapper.insert(user);
        return buildTokenResponse(user);
    }

    public TokenResponse login(LoginRequest req) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ErrorCode.ACCOUNT_DISABLED);
        }
        return buildTokenResponse(user);
    }

    private TokenResponse buildTokenResponse(User user) {
        TokenResponse resp = new TokenResponse();
        resp.setToken(jwtUtil.generateToken(user.getId(), user.getUsername()));
        resp.setUser(toUserVO(user));
        return resp;
    }

    private UserVO toUserVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setDirection(user.getDirection());
        vo.setGoal(user.getGoal());
        return vo;
    }
}

package com.zhixue.dto.auth;

import lombok.Data;

/** 登录/注册返回：token + 用户信息 */
@Data
public class TokenResponse {

    private String token;

    private UserVO user;
}

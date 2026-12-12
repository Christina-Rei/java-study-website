package com.zhixue.dto.user;

import lombok.Data;

/** 更新个人资料请求（只更新传入的非空字段） */
@Data
public class UpdateProfileRequest {

    private String nickname;
    private String email;
    private String direction;
    private String goal;
    private String avatar;
}

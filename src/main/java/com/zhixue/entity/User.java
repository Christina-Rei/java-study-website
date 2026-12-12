package com.zhixue.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表 user（数据库详细设计 §3.1）。
 */
@Data
@TableName("user")
public class User {

    /** 用户ID（自增） */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户名（唯一，登录用） */
    private String username;

    /** 密码（BCrypt 哈希） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 头像 URL */
    private String avatar;

    /** 学习方向 */
    private String direction;

    /** 学习目标 */
    private String goal;

    /** 状态：1 正常 / 0 禁用 */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

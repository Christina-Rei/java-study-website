package com.zhixue.dto.user;

import lombok.Data;

/** 当前用户信息 + 学习统计 */
@Data
public class UserMeVO {

    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String avatar;
    private String direction;
    private String goal;

    /** 已学知识点数 */
    private long learnedKpCount;

    /** 已作答题目数（去重） */
    private long doneQuestionCount;

    /** 正确率（0~1） */
    private double correctRate;
}

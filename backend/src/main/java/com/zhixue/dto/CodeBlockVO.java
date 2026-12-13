package com.zhixue.dto;

import lombok.Data;

/** 代码块（语言 + 代码 + 预期输出） */
@Data
public class CodeBlockVO {
    private String language;
    private String code;
    private String expectedOutput;
}

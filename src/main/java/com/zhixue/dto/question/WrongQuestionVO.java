package com.zhixue.dto.question;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 错题本条目 */
@Data
public class WrongQuestionVO {

    private String questionId;
    private String type;
    private Integer difficulty;
    private String stem;
    private List<String> kpIds;
    private String groupTitle;
    private Integer wrongCount;
    private LocalDateTime lastWrongAt;
    private Integer resolved;
}

package com.example.questionpaper.dto;

import lombok.Data;

/**
 * 访问日志记录请求 DTO
 */
@Data
public class VisitLogDTO {

    /**
     * 关联的答题记录ID（提交问卷时传入）
     */
    private Long answerId;
}

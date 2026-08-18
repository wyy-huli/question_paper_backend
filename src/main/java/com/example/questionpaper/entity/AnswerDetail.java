package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer_detail")
public class AnswerDetail {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("answer_id")
    private Long answerId;

    @TableField("question_id")
    private Long questionId;

    @TableField("other_text")
    private String otherText;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("updated_time")
    private LocalDateTime updatedTime;
}

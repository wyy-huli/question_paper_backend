package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer")
public class Answer {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    @TableField("id_card")
    private String idCard;

    @TableField("dept_id")
    private Long deptId;

    @TableField("status")
    private String status;

    @TableField("question_version")
    private Integer questionVersion;

    @TableField("submit_time")
    private LocalDateTime submitTime;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("updated_time")
    private LocalDateTime updatedTime;
}

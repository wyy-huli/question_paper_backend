package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("question")
public class Question {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("title")
    @NotBlank(message = "题目内容不能为空")
    @Size(max = 500, message = "题目内容长度不能超过500字")
    private String title;

    @TableField("type")
    @NotBlank(message = "题目类型不能为空")
    @Pattern(regexp = "^(single|multiple)$", message = "题目类型只能是 single（单选）或 multiple（多选）")
    private String type;

    @TableField("sort_order")
    @NotNull(message = "排序值不能为空")
    private Integer sortOrder;

    @TableField("version")
    private Integer version;

    @TableField("is_active")
    private Integer isActive;

    @TableField("has_other")
    private Integer hasOther;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("updated_time")
    private LocalDateTime updatedTime;

    @TableField(exist = false)
    private List<Option> options;
}

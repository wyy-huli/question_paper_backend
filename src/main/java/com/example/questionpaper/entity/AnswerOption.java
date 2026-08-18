package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("answer_option")
public class AnswerOption {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("answer_detail_id")
    private Long answerDetailId;

    @TableField("option_id")
    private Long optionId;

    @TableField("is_other")
    private Integer isOther;
}

package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("visit_log")
public class VisitLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("visit_time")
    private LocalDateTime visitTime;

    @TableField("answer_id")
    private Long answerId;

    /**
     * 所属部门（非持久化，查询时根据IP网段匹配）
     */
    @TableField(exist = false)
    private String deptName;
}

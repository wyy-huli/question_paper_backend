package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@TableName("dept_ip_range")
public class DeptIpRange {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("dept_id")
    @NotNull(message = "部门ID不能为空")
    private Long deptId;

    @TableField("cidr")
    @NotBlank(message = "网段不能为空")
    private String cidr;

    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 部门名称（非持久化）
     */
    @TableField(exist = false)
    private String deptName;

    /**
     * 父级部门名称（非持久化）
     */
    @TableField(exist = false)
    private String parentDeptName;
}

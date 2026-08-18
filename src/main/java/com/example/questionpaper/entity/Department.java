package com.example.questionpaper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("department")
public class Department {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("name")
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 100, message = "部门名称长度不能超过100字")
    private String name;

    @TableField("parent_id")
    private Long parentId;

    @TableField("level")
    @NotNull(message = "部门层级不能为空")
    @Min(value = 1, message = "部门层级最小为1")
    @Max(value = 2, message = "部门层级最大为2（二级部门结构）")
    private Integer level;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("is_deleted")
    private Integer isDeleted;

    @TableField("created_time")
    private LocalDateTime createdTime;

    @TableField("updated_time")
    private LocalDateTime updatedTime;

    @TableField(exist = false)
    private List<Department> children;
}

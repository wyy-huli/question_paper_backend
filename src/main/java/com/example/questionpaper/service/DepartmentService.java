package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.Department;

import java.util.List;

public interface DepartmentService extends IService<Department> {

    List<Department> getDeptTree();

    List<Department> getChildren(Long parentId);

    /**
     * 软删除部门（is_deleted=1）
     * @param id 部门ID
     */
    void softDelete(Long id);
}

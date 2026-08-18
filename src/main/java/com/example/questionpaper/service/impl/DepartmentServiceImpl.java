package com.example.questionpaper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.questionpaper.entity.Department;
import com.example.questionpaper.mapper.DepartmentMapper;
import com.example.questionpaper.service.DepartmentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Override
    public List<Department> getDeptTree() {
        // 一次性查询所有未删除部门，内存中构建树，避免 N+1；使用迭代替代递归，防栈溢出
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("is_deleted", 0);
        wrapper.orderByAsc("sort_order");
        List<Department> allDepts = list(wrapper);
        return buildTreeFromList(allDepts);
    }

    private List<Department> buildTreeFromList(List<Department> allDepts) {
        // 1. 按 parentId 分组索引
        Map<Long, List<Department>> parentMap = new HashMap<>();
        for (Department dept : allDepts) {
            Long pid = dept.getParentId() == null ? 0L : dept.getParentId();
            if (!parentMap.containsKey(pid)) {
                parentMap.put(pid, new ArrayList<>());
            }
            parentMap.get(pid).add(dept);
        }
        // 2. 迭代绑定 children（使用队列/栈风格的 Map 引用，不需要递归）
        for (Department dept : allDepts) {
            List<Department> children = parentMap.get(dept.getId());
            dept.setChildren(children == null ? new ArrayList<>() : children);
        }
        // 3. 返回根节点（parentId=0）
        List<Department> roots = parentMap.get(0L);
        return roots == null ? new ArrayList<>() : roots;
    }

    @Override
    public List<Department> getChildren(Long parentId) {
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId);
        wrapper.eq("is_deleted", 0);
        wrapper.orderByAsc("sort_order");
        return list(wrapper);
    }

    @Override
    public void softDelete(Long id) {
        Department department = new Department();
        department.setId(id);
        department.setIsDeleted(1);
        department.setUpdatedTime(LocalDateTime.now());
        updateById(department);
    }
}

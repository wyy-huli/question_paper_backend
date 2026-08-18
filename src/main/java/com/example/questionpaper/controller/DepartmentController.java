package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.entity.Department;
import com.example.questionpaper.service.DepartmentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/dept")
@Validated
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/tree")
    public Result<List<Department>> getDeptTree() {
        return Result.success(departmentService.getDeptTree());
    }

    @GetMapping("/children")
    public Result<List<Department>> getChildren(@RequestParam("parentId") @NotNull(message = "parentId不能为空") Long parentId) {
        return Result.success(departmentService.getChildren(parentId));
    }

    @GetMapping("/list")
    public Result<List<Department>> list() {
        return Result.success(departmentService.getDeptTree());
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody Department department) {
        departmentService.save(department);
        return Result.success("创建成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Department department) {
        department.setId(id);
        departmentService.updateById(department);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        departmentService.softDelete(id);
        return Result.success("删除成功", null);
    }
}

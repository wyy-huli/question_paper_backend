package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.entity.DeptIpRange;
import com.example.questionpaper.service.DeptIpRangeService;
import com.example.questionpaper.util.IpRangeUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/dept-ip-range")
@Validated
public class DeptIpRangeController {

    private final DeptIpRangeService deptIpRangeService;

    public DeptIpRangeController(DeptIpRangeService deptIpRangeService) {
        this.deptIpRangeService = deptIpRangeService;
    }

    @GetMapping("/list")
    public Result<List<DeptIpRange>> list() {
        return Result.success(deptIpRangeService.listWithDeptName());
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody DeptIpRange range) {
        validateCidr(range.getCidr());
        deptIpRangeService.save(range);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DeptIpRange range) {
        if (!deptIpRangeService.existsById(id)) {
            return Result.fail(404, "网段配置不存在");
        }
        range.setId(id);
        validateCidr(range.getCidr());
        deptIpRangeService.updateById(range);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (!deptIpRangeService.existsById(id)) {
            return Result.fail(404, "网段配置不存在");
        }
        deptIpRangeService.removeById(id);
        return Result.success("删除成功", null);
    }

    private void validateCidr(String cidr) {
        if (!IpRangeUtil.isValidCidr(cidr)) {
            throw new IllegalArgumentException("CIDR网段格式不正确，例：157.8.90.0/27");
        }
    }
}

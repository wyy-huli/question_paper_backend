package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.dto.VisitLogDTO;
import com.example.questionpaper.entity.DeptIpRange;
import com.example.questionpaper.entity.VisitLog;
import com.example.questionpaper.service.DeptIpRangeService;
import com.example.questionpaper.service.VisitLogService;
import com.example.questionpaper.util.IpRangeUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/visit")
public class VisitLogController {

    private final VisitLogService visitLogService;
    private final DeptIpRangeService deptIpRangeService;

    public VisitLogController(VisitLogService visitLogService, DeptIpRangeService deptIpRangeService) {
        this.visitLogService = visitLogService;
        this.deptIpRangeService = deptIpRangeService;
    }

    @PostMapping("/log")
    public Result<Void> logVisit(@RequestBody VisitLogDTO data, HttpServletRequest request) {
        String ip = IpRangeUtil.getClientIp(request);
        Long answerId = data != null ? data.getAnswerId() : null;
        visitLogService.recordVisit(ip, answerId);
        return Result.success("记录成功", null);
    }

    @GetMapping("/list")
    public Result<List<VisitLog>> list() {
        List<VisitLog> logs = visitLogService.list();
        // 一次性加载网段列表，内存匹配，避免 N 次查库
        List<DeptIpRange> ranges = deptIpRangeService.listWithDeptName();
        for (VisitLog log : logs) {
            String ipv4 = IpRangeUtil.convertToIpv4(log.getIpAddress());
            log.setIpAddress(ipv4);
            String deptName = deptIpRangeService.findDeptNameByIp(ipv4, ranges);
            log.setDeptName(deptName != null ? deptName : "未知");
        }
        return Result.success(logs);
    }
}

package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.service.SystemConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/config")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    public SystemConfigController(SystemConfigService systemConfigService) {
        this.systemConfigService = systemConfigService;
    }

    @GetMapping("/get")
    public Result<String> getByKey(@RequestParam("key") String key) {
        String value = systemConfigService.getByKey(key);
        if (value != null) {
            return Result.success(value);
        }
        return Result.fail(Result.CODE_NOT_FOUND, "配置不存在");
    }

    @PostMapping("/validate")
    public Result<Boolean> validatePassword(@RequestBody Map<String, String> data) {
        String password = data.get("password");
        boolean valid = systemConfigService.validatePassword(password);
        return Result.success(valid);
    }
}

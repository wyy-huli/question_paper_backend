package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.SystemConfig;

public interface SystemConfigService extends IService<SystemConfig> {

    String getByKey(String key);

    boolean validatePassword(String password);
}

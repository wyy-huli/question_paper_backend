package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.VisitLog;

public interface VisitLogService extends IService<VisitLog> {

    void recordVisit(String ipAddress, Long answerId);
}

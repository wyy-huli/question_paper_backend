package com.example.questionpaper.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.questionpaper.entity.VisitLog;
import com.example.questionpaper.mapper.VisitLogMapper;
import com.example.questionpaper.service.VisitLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class VisitLogServiceImpl extends ServiceImpl<VisitLogMapper, VisitLog> implements VisitLogService {

    @Override
    public void recordVisit(String ipAddress, Long answerId) {
        VisitLog log = new VisitLog();
        log.setIpAddress(ipAddress);
        log.setVisitTime(LocalDateTime.now());
        log.setAnswerId(answerId);
        baseMapper.insert(log);
    }
}

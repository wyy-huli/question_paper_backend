package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.Answer;

import java.util.List;
import java.util.Map;

public interface AnswerService extends IService<Answer> {

    // 创建答题记录（首次访问）
    Long createAnswer(String name, String idCard, Long deptId, Integer questionVersion);

    // 保存答题详情（自动保存）
    void saveAnswerDetail(Long answerId, List<Map<String, Object>> answers);

    // 提交问卷（传入最新 name + idCard 用于更新 + 白名单校验）
    void submitAnswer(Long answerId, String name, String idCard);

    // 获取统计
    List<Map<String, Object>> getQuestionStats(Long questionId);

    // 获取"其他"统计
    List<Map<String, Object>> getOtherStats(Long questionId);

    // 批量获取所有题目的统计（避免前端 N+1）
    Map<String, Object> getAllStats();

    // 搜索（带分页）
    com.baomidou.mybatisplus.core.metadata.IPage<Map<String, Object>> search(String name, Long deptId, long current, long size);

    // 搜索全部（不分页，用于统计、导出兼容旧调用）
    List<Map<String, Object>> searchAll(String name, Long deptId);

    // 获取个人答题详情
    List<Map<String, Object>> getPersonDetail(String name, Long deptId);

    // 导出所有数据
    List<Map<String, Object>> exportAll();
}

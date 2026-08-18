package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.Option;
import com.example.questionpaper.entity.Question;

import java.util.List;

public interface QuestionService extends IService<Question> {

    /**
     * 获取当前生效的题目列表（is_active=1）
     */
    List<Question> getQuestionsWithOptions();

    /**
     * 新增题目（version=1, is_active=1）
     * @param question 题目信息
     * @param options 选项列表
     * @return 题目ID
     */
    Long createQuestion(Question question, List<Option> options);

    /**
     * 更新题目（创建新版本）
     * 将旧版本 is_active=0，插入新版本 version+1, is_active=1
     * @param id 题目ID
     * @param question 题目信息
     * @param options 选项列表
     * @return 新版本题目ID
     */
    Long updateQuestion(Long id, Question question, List<Option> options);

    /**
     * 软删除题目（is_active=0）
     * @param id 题目ID
     */
    void deleteQuestion(Long id);
}

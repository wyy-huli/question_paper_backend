package com.example.questionpaper.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.questionpaper.entity.Option;
import com.example.questionpaper.entity.Question;
import com.example.questionpaper.mapper.OptionMapper;
import com.example.questionpaper.mapper.QuestionMapper;
import com.example.questionpaper.service.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    private final OptionMapper optionMapper;

    public QuestionServiceImpl(OptionMapper optionMapper) {
        this.optionMapper = optionMapper;
    }

    @Override
    public List<Question> getQuestionsWithOptions() {
        return baseMapper.selectWithOptions();
    }

    @Override
    @Transactional
    public Long createQuestion(Question question, List<Option> options) {
        // 设置初始版本
        question.setVersion(1);
        question.setIsActive(1);
        question.setCreatedTime(LocalDateTime.now());
        question.setUpdatedTime(LocalDateTime.now());
        
        // 保存题目
        save(question);
        
        // 保存选项，同步版本号和 is_active
        if (options != null && !options.isEmpty()) {
            for (Option option : options) {
                option.setQuestionId(question.getId());
                option.setVersion(1);
                option.setIsActive(1);
                option.setCreatedTime(LocalDateTime.now());
                optionMapper.insert(option);
            }
        }
        
        return question.getId();
    }

    @Override
    @Transactional
    public Long updateQuestion(Long id, Question question, List<Option> options) {
        // 获取原题目信息
        Question oldQuestion = getById(id);
        if (oldQuestion == null) {
            throw new IllegalArgumentException("题目不存在");
        }

        // 1. 旧题目标记为不生效（保留历史，不删除）
        UpdateWrapper<Question> deactivateQw = new UpdateWrapper<>();
        deactivateQw.eq("id", id);
        deactivateQw.set("is_active", 0);
        deactivateQw.set("updated_time", LocalDateTime.now());
        update(deactivateQw);

        // 2. 插入新题目记录（新ID，新版本，is_active=1）
        Question newQuestion = new Question();
        newQuestion.setTitle(question.getTitle() != null ? question.getTitle() : oldQuestion.getTitle());
        newQuestion.setType(question.getType() != null ? question.getType() : oldQuestion.getType());
        newQuestion.setSortOrder(question.getSortOrder() != null ? question.getSortOrder() : oldQuestion.getSortOrder());
        newQuestion.setHasOther(question.getHasOther() != null ? question.getHasOther() : oldQuestion.getHasOther());
        newQuestion.setVersion(oldQuestion.getVersion() + 1);
        newQuestion.setIsActive(1);
        newQuestion.setCreatedTime(LocalDateTime.now());
        newQuestion.setUpdatedTime(LocalDateTime.now());
        save(newQuestion);
        Long newId = newQuestion.getId();

        // 3. 旧选项标记为不生效（保留用于历史答卷关联）
        UpdateWrapper<Option> deactivateWrapper = new UpdateWrapper<>();
        deactivateWrapper.eq("question_id", id);
        deactivateWrapper.set("is_active", 0);
        optionMapper.update(null, deactivateWrapper);

        // 4. 插入新选项，关联新题目ID
        if (options != null && !options.isEmpty()) {
            for (Option option : options) {
                Option newOption = new Option();
                newOption.setQuestionId(newId);
                newOption.setContent(option.getContent());
                newOption.setSortOrder(option.getSortOrder());
                newOption.setIsOther(option.getIsOther() != null ? option.getIsOther() : 0);
                newOption.setVersion(newQuestion.getVersion());
                newOption.setIsActive(1);
                newOption.setCreatedTime(LocalDateTime.now());
                optionMapper.insert(newOption);
            }
        }

        return newId;
    }

    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        // 软删除：将 is_active 设为 0
        UpdateWrapper<Question> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("is_active", 0);
        updateWrapper.set("updated_time", LocalDateTime.now());
        update(updateWrapper);
    }
}

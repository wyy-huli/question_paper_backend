package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.entity.Question;
import com.example.questionpaper.service.QuestionService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/question")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/list")
    public Result<List<Question>> list() {
        return Result.success(questionService.getQuestionsWithOptions());
    }

    @GetMapping("/{id}")
    public Result<Question> getById(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody Question question) {
        Long id = questionService.createQuestion(question, question.getOptions());
        return Result.success("创建成功", id);
    }

    @PutMapping("/{id}")
    public Result<Long> update(@PathVariable Long id, @Valid @RequestBody Question question) {
        Long newId = questionService.updateQuestion(id, question, question.getOptions());
        return Result.success("更新成功", newId);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return Result.success("删除成功", null);
    }
}

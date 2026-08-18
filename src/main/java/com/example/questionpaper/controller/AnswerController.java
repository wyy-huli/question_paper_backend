package com.example.questionpaper.controller;

import com.example.questionpaper.common.Result;
import com.example.questionpaper.service.AnswerService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/answer")
@Validated
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping("/create")
    public Result<Long> create(@RequestBody Map<String, Object> data) {
        Object nameObj = data.get("name");
        Object idCardObj = data.get("idCard");
        Object deptIdObj = data.get("deptId");
        Object questionVersionObj = data.get("questionVersion");
        if (nameObj == null || deptIdObj == null) {
            return Result.badRequest("参数缺失：姓名和部门不能为空");
        }
        String name = nameObj.toString();
        String idCard = idCardObj != null ? idCardObj.toString() : null;
        Long deptId = Long.valueOf(deptIdObj.toString());
        Integer questionVersion = questionVersionObj != null
                ? Integer.valueOf(questionVersionObj.toString()) : 1;
        Long answerId = answerService.createAnswer(name, idCard, deptId, questionVersion);
        return Result.success("创建成功", answerId);
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Map<String, Object> data) {
        Object answerIdObj = data.get("answerId");
        Object answersObj = data.get("answers");
        if (answerIdObj == null) {
            return Result.badRequest("参数缺失：answerId不能为空");
        }
        Long answerId = Long.valueOf(answerIdObj.toString());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> answers = answersObj instanceof List
                ? (List<Map<String, Object>>) answersObj : new java.util.ArrayList<>();
        answerService.saveAnswerDetail(answerId, answers);
        return Result.success("保存成功", null);
    }

    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody Map<String, Object> data) {
        Object answerIdObj = data.get("answerId");
        Object nameObj = data.get("name");
        Object idCardObj = data.get("idCard");
        if (answerIdObj == null) {
            return Result.badRequest("参数缺失：answerId不能为空");
        }
        Long answerId = Long.valueOf(answerIdObj.toString());
        String name = nameObj != null ? nameObj.toString() : null;
        String idCard = idCardObj != null ? idCardObj.toString() : null;
        answerService.submitAnswer(answerId, name, idCard);
        return Result.success("提交成功", null);
    }

    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getStats(@RequestParam("questionId") Long questionId) {
        return Result.success(answerService.getQuestionStats(questionId));
    }

    @GetMapping("/otherStats")
    public Result<List<Map<String, Object>>> getOtherStats(@RequestParam("questionId") Long questionId) {
        return Result.success(answerService.getOtherStats(questionId));
    }

    @GetMapping("/stats/all")
    public Result<Map<String, Object>> getAllStats() {
        return Result.success(answerService.getAllStats());
    }

    @GetMapping("/search")
    public Result<com.baomidou.mybatisplus.core.metadata.IPage<Map<String, Object>>> search(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "pageNum", defaultValue = "1") @Min(value = 1, message = "页码最小为1") long pageNum,
            @RequestParam(value = "pageSize", defaultValue = "20") @Min(value = 1, message = "每页条数最小为1") @Max(value = 200, message = "每页条数最大为200") long pageSize) {
        return Result.success(answerService.search(name, deptId, pageNum, pageSize));
    }

    @GetMapping("/person")
    public Result<List<Map<String, Object>>> getByPerson(
            @RequestParam("name") String name,
            @RequestParam("deptId") Long deptId) {
        return Result.success(answerService.getPersonDetail(name, deptId));
    }

    @GetMapping("/export")
    public Result<List<Map<String, Object>>> exportAll() {
        return Result.success(answerService.exportAll());
    }
}

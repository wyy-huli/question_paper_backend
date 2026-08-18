package com.example.questionpaper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.questionpaper.entity.Answer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AnswerMapper extends BaseMapper<Answer> {

    List<Map<String, Object>> getQuestionStats(@Param("questionId") Long questionId);

    List<Map<String, Object>> getOtherStats(@Param("questionId") Long questionId);

    List<Map<String, Object>> getAllQuestionStats();

    List<Map<String, Object>> getAllOtherStats();

    List<Map<String, Object>> searchByCondition(@Param("name") String name, @Param("deptId") Long deptId);

    IPage<Map<String, Object>> searchByConditionPage(IPage<Map<String, Object>> page,
                                                      @Param("name") String name,
                                                      @Param("deptId") Long deptId);

    List<Map<String, Object>> getAnswersByPerson(@Param("name") String name, @Param("deptId") Long deptId, @Param("submitTime") String submitTime);

    List<Map<String, Object>> exportAll();
}

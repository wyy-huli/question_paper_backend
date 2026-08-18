package com.example.questionpaper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.questionpaper.entity.AnswerOption;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface AnswerOptionMapper extends BaseMapper<AnswerOption> {

    List<AnswerOption> selectByAnswerDetailId(@Param("answerDetailId") Long answerDetailId);

    /**
     * 批量查询多个答题详情的选项
     */
    List<AnswerOption> selectByAnswerDetailIds(@Param("answerDetailIds") Set<Long> answerDetailIds);
}

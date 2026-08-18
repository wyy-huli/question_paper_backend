package com.example.questionpaper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.questionpaper.entity.AnswerDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface AnswerDetailMapper extends BaseMapper<AnswerDetail> {

    List<AnswerDetail> selectByAnswerId(@Param("answerId") Long answerId);

    /**
     * 批量查询多个答题记录的详情
     */
    List<AnswerDetail> selectByAnswerIds(@Param("answerIds") Set<Long> answerIds);
}

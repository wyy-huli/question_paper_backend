package com.example.questionpaper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.questionpaper.entity.Department;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

    List<Department> selectTreeByParentId(Long parentId);
}

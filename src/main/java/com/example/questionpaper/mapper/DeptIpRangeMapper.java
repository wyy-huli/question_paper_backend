package com.example.questionpaper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.questionpaper.entity.DeptIpRange;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DeptIpRangeMapper extends BaseMapper<DeptIpRange> {

    /**
     * 查询所有网段及关联的部门名称
     */
    @Select("SELECT r.*, d.name as dept_name, p.name as parent_dept_name " +
            "FROM dept_ip_range r " +
            "LEFT JOIN department d ON r.dept_id = d.id " +
            "LEFT JOIN department p ON d.parent_id = p.id " +
            "ORDER BY r.id DESC")
    List<DeptIpRange> selectAllWithDeptName();

    /**
     * 根据部门ID查询网段列表
     */
    @Select("SELECT * FROM dept_ip_range WHERE dept_id = #{deptId}")
    List<DeptIpRange> selectByDeptId(@Param("deptId") Long deptId);
}

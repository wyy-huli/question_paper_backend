package com.example.questionpaper.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.questionpaper.entity.DeptIpRange;

import java.util.List;

public interface DeptIpRangeService extends IService<DeptIpRange> {

    boolean existsById(Long id);

    List<DeptIpRange> listWithDeptName();

    /**
     * 根据IP地址查询所属部门名称（一级-二级格式）
     * @param ip IPv4地址
     * @return 部门名称，未匹配返回null
     */
    String findDeptNameByIp(String ip);

    /**
     * 批量匹配：根据IP地址查询所属部门名称（内存匹配，避免 N 次查库）
     * @param ip IPv4地址
     * @param ranges 已加载的网段列表（含部门名称）
     * @return 部门名称，未匹配返回null
     */
    String findDeptNameByIp(String ip, List<DeptIpRange> ranges);
}

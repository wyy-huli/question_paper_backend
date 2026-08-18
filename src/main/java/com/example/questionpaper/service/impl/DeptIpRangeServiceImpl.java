package com.example.questionpaper.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.questionpaper.entity.DeptIpRange;
import com.example.questionpaper.mapper.DeptIpRangeMapper;
import com.example.questionpaper.service.DeptIpRangeService;
import com.example.questionpaper.util.IpRangeUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeptIpRangeServiceImpl extends ServiceImpl<DeptIpRangeMapper, DeptIpRange> implements DeptIpRangeService {

    @Override
    public boolean existsById(Long id) {
        return getById(id) != null;
    }

    @Override
    public List<DeptIpRange> listWithDeptName() {
        return baseMapper.selectAllWithDeptName();
    }

    @Override
    public String findDeptNameByIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return null;
        }
        // 使用关联查询，确保 deptName/parentDeptName 被填充
        return findDeptNameByIp(ip, baseMapper.selectAllWithDeptName());
    }

    @Override
    public String findDeptNameByIp(String ip, List<DeptIpRange> ranges) {
        if (ip == null || ip.isEmpty() || ranges == null || ranges.isEmpty()) {
            return null;
        }
        for (DeptIpRange range : ranges) {
            if (IpRangeUtil.isInRange(ip, range.getCidr())) {
                String parent = range.getParentDeptName();
                String self = range.getDeptName();
                if (parent != null && !parent.isEmpty()) {
                    return parent + "-" + self;
                }
                return self;
            }
        }
        return null;
    }
}

package com.example.questionpaper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.questionpaper.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    SystemConfig selectByConfigKey(@Param("configKey") String configKey);
}

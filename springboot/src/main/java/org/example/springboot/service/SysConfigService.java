package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.SysConfigResponseDTO;
import org.example.springboot.entity.SysConfig;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.SysConfigMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统配置服务类
 */
@Slf4j
@Service
public class SysConfigService {

    @Resource
    private SysConfigMapper sysConfigMapper;

    /**
     * 根据配置键获取配置
     *
     * @param configKey 配置键
     * @return 配置响应DTO
     */
    public SysConfigResponseDTO getConfigByKey(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = sysConfigMapper.selectOne(wrapper);
        
        if (config == null) {
            throw new BusinessException("配置项不存在: " + configKey);
        }
        
        return convertToDTO(config);
    }

    /**
     * 获取所有配置列表
     *
     * @return 配置列表
     */
    public List<SysConfigResponseDTO> getAllConfigs() {
        List<SysConfig> configs = sysConfigMapper.selectList(null);
        return configs.stream().map(this::convertToDTO).toList();
    }

    /**
     * 更新配置值
     *
     * @param configKey   配置键
     * @param configValue 配置值
     */
    public void updateConfig(String configKey, String configValue) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = sysConfigMapper.selectOne(wrapper);
        
        if (config == null) {
            throw new BusinessException("配置项不存在: " + configKey);
        }
        
        config.setConfigValue(configValue);
        config.setUpdateTime(LocalDateTime.now());
        sysConfigMapper.updateById(config);
        log.info("更新配置项: {} = {}", configKey, configValue);
    }

    /**
     * 获取配置值（字符串）
     *
     * @param configKey 配置键
     * @return 配置值
     */
    public String getConfigValue(String configKey) {
        SysConfigResponseDTO config = getConfigByKey(configKey);
        return config.getConfigValue();
    }

    /**
     * 实体转DTO
     */
    private SysConfigResponseDTO convertToDTO(SysConfig config) {
        return SysConfigResponseDTO.builder()
                .id(config.getId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .remark(config.getRemark())
                .updateTime(config.getUpdateTime())
                .build();
    }
}

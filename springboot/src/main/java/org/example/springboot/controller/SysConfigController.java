package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.SysConfigResponseDTO;
import org.example.springboot.service.SysConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/config")
@Tag(name = "系统配置管理")
public class SysConfigController {

    @Resource
    private SysConfigService sysConfigService;

    /**
     * 获取所有配置列表
     */
    @Operation(summary = "获取所有配置列表")
    @GetMapping("/list")
    public Result<List<SysConfigResponseDTO>> getAllConfigs() {
        log.info("查询所有系统配置");
        List<SysConfigResponseDTO> configs = sysConfigService.getAllConfigs();
        return Result.success(configs);
    }

    /**
     * 根据配置键获取配置
     */
    @Operation(summary = "根据配置键获取配置")
    @GetMapping("/{key}")
    public Result<SysConfigResponseDTO> getConfigByKey(
            @Parameter(description = "配置键") @PathVariable String key) {
        log.info("查询配置项: {}", key);
        SysConfigResponseDTO config = sysConfigService.getConfigByKey(key);
        return Result.success(config);
    }

    /**
     * 更新配置值
     */
    @Operation(summary = "更新配置值")
    @PutMapping("/{key}")
    public Result<Void> updateConfig(
            @Parameter(description = "配置键") @PathVariable String key,
            @Parameter(description = "配置值") @RequestParam String value) {
        log.info("更新配置项: {} = {}", key, value);
        sysConfigService.updateConfig(key, value);
        return Result.success();
    }
}

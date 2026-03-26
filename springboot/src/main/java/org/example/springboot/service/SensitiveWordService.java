package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.SensitiveWordBatchDTO;
import org.example.springboot.dto.response.SensitiveWordResponseDTO;
import org.example.springboot.entity.SensitiveWord;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.SensitiveWordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 敏感词服务类
 */
@Slf4j
@Service
public class SensitiveWordService {

    @Resource
    private SensitiveWordMapper sensitiveWordMapper;

    /**
     * 敏感词缓存（线程安全）
     */
    private final CopyOnWriteArrayList<String> sensitiveWordCache = new CopyOnWriteArrayList<>();

    /**
     * 服务启动时加载敏感词到缓存
     */
    @PostConstruct
    public void initCache() {
        refreshCache();
        log.info("敏感词缓存初始化完成，共加载 {} 个敏感词", sensitiveWordCache.size());
    }

    /**
     * 刷新敏感词缓存
     */
    public void refreshCache() {
        List<SensitiveWord> allWords = sensitiveWordMapper.selectList(null);
        sensitiveWordCache.clear();
        sensitiveWordCache.addAll(
                allWords.stream()
                        .map(SensitiveWord::getWord)
                        .map(String::toLowerCase)
                        .collect(Collectors.toList())
        );
        log.info("敏感词缓存已刷新，当前共 {} 个敏感词", sensitiveWordCache.size());
    }

    // ==================== 敏感词检测方法 ====================

    /**
     * 检测文本是否包含敏感词
     *
     * @param text 待检测文本
     * @return true-包含敏感词，false-不包含
     */
    public boolean containsSensitiveWord(String text) {
        if (StrUtil.isBlank(text) || sensitiveWordCache.isEmpty()) {
            return false;
        }
        String lowerText = text.toLowerCase();
        for (String word : sensitiveWordCache) {
            if (lowerText.contains(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 查找文本中包含的所有敏感词
     *
     * @param text 待检测文本
     * @return 匹配到的敏感词列表
     */
    public List<String> findSensitiveWords(String text) {
        List<String> foundWords = new ArrayList<>();
        if (StrUtil.isBlank(text) || sensitiveWordCache.isEmpty()) {
            return foundWords;
        }
        String lowerText = text.toLowerCase();
        for (String word : sensitiveWordCache) {
            if (lowerText.contains(word)) {
                foundWords.add(word);
            }
        }
        return foundWords;
    }

    /**
     * 检测文本并抛出异常（供业务模块调用）
     *
     * @param text      待检测文本
     * @param fieldName 字段名称（用于错误提示）
     */
    public void checkAndThrow(String text, String fieldName) {
        List<String> foundWords = findSensitiveWords(text);
        if (!foundWords.isEmpty()) {
            String wordsStr = String.join("、", foundWords);
            throw new BusinessException(fieldName + "包含敏感词：" + wordsStr + "，请修改后重新提交");
        }
    }

    // ==================== 敏感词管理方法 ====================

    /**
     * 分页查询敏感词
     *
     * @param current 当前页
     * @param size    每页大小
     * @param keyword 搜索关键词
     * @return 分页结果
     */
    public Page<SensitiveWordResponseDTO> getPage(Long current, Long size, String keyword) {
        Page<SensitiveWord> page = new Page<>(current, size);
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(SensitiveWord::getWord, keyword);
        }
        wrapper.orderByDesc(SensitiveWord::getCreateTime);
        
        Page<SensitiveWord> resultPage = sensitiveWordMapper.selectPage(page, wrapper);
        
        Page<SensitiveWordResponseDTO> dtoPage = new Page<>(current, size, resultPage.getTotal());
        dtoPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        return dtoPage;
    }

    /**
     * 获取所有敏感词列表
     *
     * @return 敏感词列表
     */
    public List<SensitiveWordResponseDTO> getAll() {
        List<SensitiveWord> list = sensitiveWordMapper.selectList(
                new LambdaQueryWrapper<SensitiveWord>().orderByDesc(SensitiveWord::getCreateTime)
        );
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 添加敏感词
     *
     * @param word 敏感词
     * @return 敏感词ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long addWord(String word) {
        if (StrUtil.isBlank(word)) {
            throw new BusinessException("敏感词不能为空");
        }
        
        String trimmedWord = word.trim();
        if (trimmedWord.length() > 50) {
            throw new BusinessException("敏感词长度不能超过50个字符");
        }
        
        // 检查是否已存在
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensitiveWord::getWord, trimmedWord);
        if (sensitiveWordMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该敏感词已存在");
        }
        
        SensitiveWord sensitiveWord = SensitiveWord.builder()
                .word(trimmedWord)
                .createTime(LocalDateTime.now())
                .build();
        sensitiveWordMapper.insert(sensitiveWord);
        
        // 刷新缓存
        refreshCache();
        log.info("添加敏感词: {}", trimmedWord);
        
        return sensitiveWord.getId();
    }

    /**
     * 批量添加敏感词
     *
     * @param batchDTO 批量添加DTO
     * @return 成功添加的数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchAdd(SensitiveWordBatchDTO batchDTO) {
        if (batchDTO.getWords() == null || batchDTO.getWords().isEmpty()) {
            throw new BusinessException("敏感词列表不能为空");
        }
        
        int successCount = 0;
        for (String word : batchDTO.getWords()) {
            if (StrUtil.isBlank(word)) {
                continue;
            }
            String trimmedWord = word.trim();
            if (trimmedWord.length() > 50) {
                continue;
            }
            
            // 检查是否已存在
            LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SensitiveWord::getWord, trimmedWord);
            if (sensitiveWordMapper.selectCount(wrapper) > 0) {
                continue;
            }
            
            SensitiveWord sensitiveWord = SensitiveWord.builder()
                    .word(trimmedWord)
                    .createTime(LocalDateTime.now())
                    .build();
            sensitiveWordMapper.insert(sensitiveWord);
            successCount++;
        }
        
        // 刷新缓存
        refreshCache();
        log.info("批量添加敏感词完成，成功添加 {} 个", successCount);
        
        return successCount;
    }

    /**
     * 删除敏感词
     *
     * @param id 敏感词ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteWord(Long id) {
        SensitiveWord sensitiveWord = sensitiveWordMapper.selectById(id);
        if (sensitiveWord == null) {
            throw new BusinessException("敏感词不存在");
        }
        
        sensitiveWordMapper.deleteById(id);
        
        // 刷新缓存
        refreshCache();
        log.info("删除敏感词: {}", sensitiveWord.getWord());
    }

    /**
     * 批量删除敏感词
     *
     * @param ids ID列表
     * @return 成功删除的数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("ID列表不能为空");
        }
        
        int count = sensitiveWordMapper.deleteBatchIds(ids);
        
        // 刷新缓存
        refreshCache();
        log.info("批量删除敏感词完成，成功删除 {} 个", count);
        
        return count;
    }

    /**
     * 实体转DTO
     */
    private SensitiveWordResponseDTO convertToDTO(SensitiveWord entity) {
        return SensitiveWordResponseDTO.builder()
                .id(entity.getId())
                .word(entity.getWord())
                .createTime(entity.getCreateTime())
                .build();
    }
}

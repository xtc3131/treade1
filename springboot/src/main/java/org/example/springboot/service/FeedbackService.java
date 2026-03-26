package org.example.springboot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.FeedbackReplyDTO;
import org.example.springboot.dto.command.FeedbackSubmitDTO;
import org.example.springboot.dto.response.FeedbackResponseDTO;
import org.example.springboot.entity.Feedback;
import org.example.springboot.entity.User;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.FeedbackMapper;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.convert.FeedbackConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 反馈服务类
 */
@Slf4j
@Service
public class FeedbackService {

    @Resource
    private FeedbackMapper feedbackMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private SensitiveWordService sensitiveWordService;

    // 反馈状态
    private static final int STATUS_PENDING = 0;      // 待处理
    private static final int STATUS_PROCESSING = 1;   // 处理中
    private static final int STATUS_PROCESSED = 2;    // 已处理

    /**
     * 提交反馈
     *
     * @param currentUserId 当前用户ID
     * @param submitDTO     提交参数
     * @return 反馈ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long submitFeedback(Long currentUserId, FeedbackSubmitDTO submitDTO) {
        // 1. 验证反馈类型
        if (submitDTO.getType() < 1 || submitDTO.getType() > 5) {
            throw new BusinessException("无效的反馈类型");
        }

        // 2. 敏感词检测
        sensitiveWordService.checkAndThrow(submitDTO.getContent(), "反馈内容");

        // 3. 创建反馈
        Feedback feedback = Feedback.builder()
                .userId(currentUserId)
                .type(submitDTO.getType())
                .content(submitDTO.getContent())
                .status(STATUS_PENDING)
                .createTime(LocalDateTime.now())
                .build();
        
        // 3. 处理图片列表
        if (submitDTO.getImages() != null && !submitDTO.getImages().isEmpty()) {
            try {
                feedback.setImages(objectMapper.writeValueAsString(submitDTO.getImages()));
            } catch (JsonProcessingException e) {
                log.error("序列化图片列表失败", e);
            }
        }
        
        feedbackMapper.insert(feedback);

        log.info("用户提交反馈: userId={}, feedbackId={}, type={}", 
                currentUserId, feedback.getId(), submitDTO.getType());

        return feedback.getId();
    }

    /**
     * 获取我的反馈列表
     *
     * @param currentUserId 当前用户ID
     * @return 反馈列表
     */
    public List<FeedbackResponseDTO> getMyFeedbackList(Long currentUserId) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getUserId, currentUserId);
        wrapper.orderByDesc(Feedback::getCreateTime);

        List<Feedback> feedbackList = feedbackMapper.selectList(wrapper);

        return feedbackList.stream()
                .map(FeedbackConvert::toResponseDTO)
                .toList();
    }

    /**
     * 获取反馈详情
     *
     * @param currentUserId 当前用户ID
     * @param feedbackId    反馈ID
     * @param isAdmin       是否管理员
     * @return 反馈详情
     */
    public FeedbackResponseDTO getFeedbackDetail(Long currentUserId, Long feedbackId, boolean isAdmin) {
        Feedback feedback = feedbackMapper.selectById(feedbackId);
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }

        // 非管理员只能查看自己的反馈
        if (!isAdmin && !feedback.getUserId().equals(currentUserId)) {
            throw new BusinessException("无权查看此反馈");
        }

        FeedbackResponseDTO dto = FeedbackConvert.toResponseDTO(feedback);

        // 获取用户名
        User user = userMapper.selectById(feedback.getUserId());
        if (user != null) {
            dto.setUsername(user.getUsername());
        }

        return dto;
    }

    /**
     * 分页查询反馈（管理端）
     *
     * @param current 当前页
     * @param size    每页大小
     * @param type    反馈类型
     * @param status  反馈状态
     * @return 分页结果
     */
    public Page<FeedbackResponseDTO> getFeedbackPage(Long current, Long size, Integer type, Integer status) {
        Page<Feedback> page = new Page<>(current, size);

        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Feedback::getType, type);
        }
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        wrapper.orderByDesc(Feedback::getCreateTime);

        Page<Feedback> feedbackPage = feedbackMapper.selectPage(page, wrapper);

        // 转换结果
        Page<FeedbackResponseDTO> resultPage = new Page<>(current, size, feedbackPage.getTotal());
        List<FeedbackResponseDTO> records = feedbackPage.getRecords().stream()
                .map(feedback -> {
                    FeedbackResponseDTO dto = FeedbackConvert.toResponseDTO(feedback);
                    // 获取用户名
                    User user = userMapper.selectById(feedback.getUserId());
                    if (user != null) {
                        dto.setUsername(user.getUsername());
                    }
                    return dto;
                })
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 回复反馈
     *
     * @param replyDTO 回复参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void replyFeedback(FeedbackReplyDTO replyDTO) {
        Feedback feedback = feedbackMapper.selectById(replyDTO.getId());
        if (feedback == null) {
            throw new BusinessException("反馈不存在");
        }

        // 更新反馈
        feedback.setReply(replyDTO.getReply());
        feedback.setReplyTime(LocalDateTime.now());
        feedback.setStatus(STATUS_PROCESSED);
        feedbackMapper.updateById(feedback);

        log.info("管理员回复反馈: feedbackId={}", replyDTO.getId());
    }
}

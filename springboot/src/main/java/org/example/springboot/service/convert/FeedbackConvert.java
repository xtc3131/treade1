package org.example.springboot.service.convert;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.springboot.dto.response.FeedbackResponseDTO;
import org.example.springboot.entity.Feedback;

import java.util.ArrayList;
import java.util.List;

/**
 * 反馈对象转换类
 */
public class FeedbackConvert {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 反馈类型映射
     */
    private static final String[] TYPE_NAMES = {"", "配送问题", "支付问题", "认证问题", "举报", "其他"};

    /**
     * 反馈状态映射
     */
    private static final String[] STATUS_NAMES = {"待处理", "处理中", "已处理"};

    /**
     * Entity转ResponseDTO
     */
    public static FeedbackResponseDTO toResponseDTO(Feedback feedback) {
        if (feedback == null) {
            return null;
        }
        FeedbackResponseDTO dto = new FeedbackResponseDTO();
        dto.setId(feedback.getId());
        dto.setUserId(feedback.getUserId());
        dto.setType(feedback.getType());
        dto.setTypeName(getTypeName(feedback.getType()));
        dto.setContent(feedback.getContent());
        dto.setStatus(feedback.getStatus());
        dto.setStatusName(getStatusName(feedback.getStatus()));
        dto.setReply(feedback.getReply());
        dto.setReplyTime(feedback.getReplyTime());
        dto.setCreateTime(feedback.getCreateTime());
        
        // 解析图片列表
        if (feedback.getImages() != null && !feedback.getImages().isEmpty()) {
            try {
                List<String> images = objectMapper.readValue(feedback.getImages(), new TypeReference<List<String>>() {});
                dto.setImages(images);
            } catch (JsonProcessingException e) {
                dto.setImages(new ArrayList<>());
            }
        }
        
        return dto;
    }

    /**
     * 获取类型名称
     */
    public static String getTypeName(Integer type) {
        if (type == null || type < 1 || type > 5) {
            return "未知";
        }
        return TYPE_NAMES[type];
    }

    /**
     * 获取状态名称
     */
    public static String getStatusName(Integer status) {
        if (status == null || status < 0 || status > 2) {
            return "未知";
        }
        return STATUS_NAMES[status];
    }
}

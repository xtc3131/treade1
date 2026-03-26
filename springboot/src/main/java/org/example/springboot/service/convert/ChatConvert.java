package org.example.springboot.service.convert;

import org.example.springboot.dto.response.MessageResponseDTO;
import org.example.springboot.dto.response.SessionResponseDTO;
import org.example.springboot.entity.ChatMessage;
import org.example.springboot.entity.ChatSession;

import java.time.format.DateTimeFormatter;

/**
 * 聊天模块转换工具类
 */
public class ChatConvert {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * ChatSession 转 SessionResponseDTO
     */
    public static SessionResponseDTO toSessionResponse(ChatSession session) {
        if (session == null) {
            return null;
        }
        return SessionResponseDTO.builder()
                .id(session.getId())
                .lastMessage(session.getLastMessage())
                .lastTime(session.getLastTime() != null ? session.getLastTime().format(FORMATTER) : null)
                .createTime(session.getCreateTime() != null ? session.getCreateTime().format(FORMATTER) : null)
                .build();
    }

    /**
     * ChatMessage 转 MessageResponseDTO
     */
    public static MessageResponseDTO toMessageResponse(ChatMessage message) {
        if (message == null) {
            return null;
        }
        return MessageResponseDTO.builder()
                .id(message.getId())
                .sessionId(message.getSessionId())
                .senderId(message.getSenderId())
                .receiverId(message.getReceiverId())
                .content(message.getContent())
                .msgType(message.getMsgType())
                .isRead(message.getIsRead())
                .createTime(message.getCreateTime() != null ? message.getCreateTime().format(FORMATTER) : null)
                .build();
    }
}

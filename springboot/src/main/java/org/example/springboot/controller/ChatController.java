package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.MessageSendDTO;
import org.example.springboot.dto.command.SessionCreateDTO;
import org.example.springboot.dto.response.MessageResponseDTO;
import org.example.springboot.dto.response.SessionResponseDTO;
import org.example.springboot.service.ChatService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/chat")
@Tag(name = "聊天管理")
public class ChatController {

    @Resource
    private ChatService chatService;

    @Operation(summary = "创建或获取会话")
    @PostMapping("/session/create")
    public Result<SessionResponseDTO> createOrGetSession(@Valid @RequestBody SessionCreateDTO createDTO) {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        SessionResponseDTO result = chatService.createOrGetSession(currentUserId, createDTO);
        return Result.success(result);
    }

    @Operation(summary = "获取会话列表")
    @GetMapping("/session/list")
    public Result<List<SessionResponseDTO>> getSessionList() {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        List<SessionResponseDTO> result = chatService.getSessionList(currentUserId);
        return Result.success(result);
    }


    @Operation(summary = "获取消息列表")
    @GetMapping("/message/list")
    public Result<Page<MessageResponseDTO>> getMessageList(
            @Parameter(description = "会话ID") @RequestParam Long sessionId,
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Long size) {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        Page<MessageResponseDTO> result = chatService.getMessageList(currentUserId, sessionId, current, size);
        return Result.success(result);
    }

    @Operation(summary = "发送消息")
    @PostMapping("/message/send")
    public Result<MessageResponseDTO> sendMessage(@Valid @RequestBody MessageSendDTO sendDTO) {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        MessageResponseDTO result = chatService.sendMessage(currentUserId, sendDTO);
        return Result.success(result);
    }

    @Operation(summary = "标记消息已读")
    @PutMapping("/message/read")
    public Result<Void> markMessagesAsRead(
            @Parameter(description = "会话ID") @RequestParam Long sessionId) {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        chatService.markMessagesAsRead(currentUserId, sessionId);
        return Result.success();
    }

    @Operation(summary = "获取未读消息总数")
    @GetMapping("/unread/count")
    public Result<Integer> getUnreadCount() {
        Long currentUserId = JwtTokenUtils.getCurrentUserId();
        Integer count = chatService.getUnreadCount(currentUserId);
        return Result.success(count);
    }
}

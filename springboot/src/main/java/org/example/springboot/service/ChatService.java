package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.MessageSendDTO;
import org.example.springboot.dto.command.SessionCreateDTO;
import org.example.springboot.dto.response.MessageResponseDTO;
import org.example.springboot.dto.response.SessionResponseDTO;
import org.example.springboot.entity.*;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.*;
import org.example.springboot.service.convert.ChatConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 聊天服务类
 */
@Slf4j
@Service
public class ChatService {

    @Resource
    private ChatSessionMapper chatSessionMapper;

    @Resource
    private ChatMessageMapper chatMessageMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserAuthMapper userAuthMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private SensitiveWordService sensitiveWordService;

    // 消息类型
    private static final int MSG_TYPE_TEXT = 1;
    private static final int MSG_TYPE_IMAGE = 2;

    // 已读状态
    private static final int READ_NO = 0;
    private static final int READ_YES = 1;

    // 认证状态：已认证
    private static final int AUTH_STATUS_AUTHENTICATED = 2;


    /**
     * 创建或获取会话
     *
     * @param currentUserId 当前用户ID
     * @param createDTO     创建参数
     * @return 会话响应
     */
    @Transactional(rollbackFor = Exception.class)
    public SessionResponseDTO createOrGetSession(Long currentUserId, SessionCreateDTO createDTO) {
        Long targetUserId = createDTO.getTargetUserId();

        // 1. 不能与自己聊天
        if (currentUserId.equals(targetUserId)) {
            throw new BusinessException("不能与自己发起聊天");
        }

        // 2. 检查当前用户认证状态
        checkUserAuth(currentUserId);

        // 3. 检查目标用户是否存在
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new BusinessException("目标用户不存在");
        }

        // 4. 查找是否已存在会话（双向查找）
        ChatSession session = findExistingSession(currentUserId, targetUserId);

        if (session == null) {
            // 5. 创建新会话
            session = ChatSession.builder()
                    .user1Id(currentUserId)
                    .user2Id(targetUserId)
                    .createTime(LocalDateTime.now())
                    .build();
            chatSessionMapper.insert(session);
            log.info("创建新会话: sessionId={}, user1={}, user2={}", session.getId(), currentUserId, targetUserId);
        }

        // 6. 如果有物品ID，发送物品引用消息
        if (StrUtil.isNotBlank(createDTO.getGoodsId())) {
            sendGoodsReferenceMessage(session.getId(), currentUserId, targetUserId, createDTO.getGoodsId());
        }

        return buildSessionResponse(session, currentUserId);
    }

    /**
     * 获取会话列表
     *
     * @param currentUserId 当前用户ID
     * @return 会话列表
     */
    public List<SessionResponseDTO> getSessionList(Long currentUserId) {
        // 查询当前用户参与的所有会话
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUser1Id, currentUserId)
                .or()
                .eq(ChatSession::getUser2Id, currentUserId);
        wrapper.orderByDesc(ChatSession::getLastTime);

        List<ChatSession> sessions = chatSessionMapper.selectList(wrapper);

        List<SessionResponseDTO> result = new ArrayList<>();
        for (ChatSession session : sessions) {
            SessionResponseDTO dto = buildSessionResponse(session, currentUserId);
            result.add(dto);
        }

        return result;
    }

    /**
     * 发送消息
     *
     * @param currentUserId 当前用户ID
     * @param sendDTO       发送参数
     * @return 消息响应
     */
    @Transactional(rollbackFor = Exception.class)
    public MessageResponseDTO sendMessage(Long currentUserId, MessageSendDTO sendDTO) {
        // 1. 检查会话是否存在
        ChatSession session = chatSessionMapper.selectById(sendDTO.getSessionId());
        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        // 2. 检查当前用户是否为会话参与者
        if (!session.getUser1Id().equals(currentUserId) && !session.getUser2Id().equals(currentUserId)) {
            throw new BusinessException("无权在此会话中发送消息");
        }

        // 3. 敏感词检测（仅对文本消息进行检测）
        if (sendDTO.getMsgType() == null || sendDTO.getMsgType() == MSG_TYPE_TEXT) {
            sensitiveWordService.checkAndThrow(sendDTO.getContent(), "消息内容");
        }

        // 4. 确定接收者
        Long receiverId = session.getUser1Id().equals(currentUserId) ? session.getUser2Id() : session.getUser1Id();

        // 5. 检查接收者状态
        User receiver = userMapper.selectById(receiverId);
        if (receiver == null || "0".equals(receiver.getStatus())) {
            throw new BusinessException("对方账号已被禁用，无法发送消息");
        }

        // 6. 创建消息
        ChatMessage message = ChatMessage.builder()
                .sessionId(sendDTO.getSessionId())
                .senderId(currentUserId)
                .receiverId(receiverId)
                .content(sendDTO.getContent())
                .msgType(sendDTO.getMsgType() != null ? sendDTO.getMsgType() : MSG_TYPE_TEXT)
                .isRead(READ_NO)
                .createTime(LocalDateTime.now())
                .build();
        chatMessageMapper.insert(message);

        // 7. 更新会话最后消息
        String lastMessage = sendDTO.getMsgType() != null && sendDTO.getMsgType() == MSG_TYPE_IMAGE 
                ? "[图片]" : sendDTO.getContent();
        if (lastMessage.length() > 200) {
            lastMessage = lastMessage.substring(0, 200);
        }
        session.setLastMessage(lastMessage);
        session.setLastTime(LocalDateTime.now());
        chatSessionMapper.updateById(session);

        log.info("发送消息: messageId={}, sessionId={}, sender={}, receiver={}", 
                message.getId(), sendDTO.getSessionId(), currentUserId, receiverId);

        return buildMessageResponse(message, currentUserId);
    }


    /**
     * 获取消息列表（分页）
     *
     * @param currentUserId 当前用户ID
     * @param sessionId     会话ID
     * @param current       当前页
     * @param size          每页大小
     * @return 分页结果
     */
    public Page<MessageResponseDTO> getMessageList(Long currentUserId, Long sessionId, Long current, Long size) {
        // 1. 检查会话是否存在
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        // 2. 检查当前用户是否为会话参与者
        if (!session.getUser1Id().equals(currentUserId) && !session.getUser2Id().equals(currentUserId)) {
            throw new BusinessException("无权查看此会话消息");
        }

        // 3. 分页查询消息
        Page<ChatMessage> page = new Page<>(current, size);
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId);
        wrapper.orderByDesc(ChatMessage::getCreateTime);

        Page<ChatMessage> messagePage = chatMessageMapper.selectPage(page, wrapper);

        // 4. 转换结果
        Page<MessageResponseDTO> resultPage = new Page<>(current, size, messagePage.getTotal());
        List<MessageResponseDTO> records = messagePage.getRecords().stream()
                .map(msg -> buildMessageResponse(msg, currentUserId))
                .toList();
        resultPage.setRecords(records);

        return resultPage;
    }

    /**
     * 标记消息已读
     *
     * @param currentUserId 当前用户ID
     * @param sessionId     会话ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void markMessagesAsRead(Long currentUserId, Long sessionId) {
        // 1. 检查会话是否存在
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException("会话不存在");
        }

        // 2. 检查当前用户是否为会话参与者
        if (!session.getUser1Id().equals(currentUserId) && !session.getUser2Id().equals(currentUserId)) {
            throw new BusinessException("无权操作此会话");
        }

        // 3. 将该会话中对方发送给自己的未读消息标记为已读
        LambdaUpdateWrapper<ChatMessage> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ChatMessage::getSessionId, sessionId)
                .eq(ChatMessage::getReceiverId, currentUserId)
                .eq(ChatMessage::getIsRead, READ_NO)
                .set(ChatMessage::getIsRead, READ_YES);
        chatMessageMapper.update(null, updateWrapper);

        log.info("标记消息已读: sessionId={}, userId={}", sessionId, currentUserId);
    }

    /**
     * 获取未读消息总数
     *
     * @param currentUserId 当前用户ID
     * @return 未读消息数
     */
    public Integer getUnreadCount(Long currentUserId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getReceiverId, currentUserId)
                .eq(ChatMessage::getIsRead, READ_NO);
        return Math.toIntExact(chatMessageMapper.selectCount(wrapper));
    }

    // ==================== 私有方法 ====================

    /**
     * 检查用户认证状态
     */
    private void checkUserAuth(Long userId) {
        LambdaQueryWrapper<UserAuth> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAuth::getUserId, userId);
        UserAuth userAuth = userAuthMapper.selectOne(wrapper);

        if (userAuth == null || userAuth.getAuthStatus() != AUTH_STATUS_AUTHENTICATED) {
            throw new BusinessException("请先完成校园认证后再发起聊天");
        }
    }

    /**
     * 查找已存在的会话（双向查找）
     */
    private ChatSession findExistingSession(Long userId1, Long userId2) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(ChatSession::getUser1Id, userId1).eq(ChatSession::getUser2Id, userId2))
                .or(w -> w.eq(ChatSession::getUser1Id, userId2).eq(ChatSession::getUser2Id, userId1));
        return chatSessionMapper.selectOne(wrapper);
    }

    /**
     * 发送物品引用消息
     */
    private void sendGoodsReferenceMessage(Long sessionId, Long senderId, Long receiverId, String goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return;
        }

        String content = String.format("[物品咨询] %s ¥%.2f", goods.getTitle(), goods.getPrice());

        ChatMessage message = ChatMessage.builder()
                .sessionId(sessionId)
                .senderId(senderId)
                .receiverId(receiverId)
                .content(content)
                .msgType(MSG_TYPE_TEXT)
                .isRead(READ_NO)
                .createTime(LocalDateTime.now())
                .build();
        chatMessageMapper.insert(message);

        // 更新会话最后消息
        ChatSession session = chatSessionMapper.selectById(sessionId);
        session.setLastMessage(content);
        session.setLastTime(LocalDateTime.now());
        chatSessionMapper.updateById(session);
    }

    /**
     * 构建会话响应DTO
     */
    private SessionResponseDTO buildSessionResponse(ChatSession session, Long currentUserId) {
        SessionResponseDTO dto = ChatConvert.toSessionResponse(session);

        // 确定对方用户ID
        Long targetUserId = session.getUser1Id().equals(currentUserId) 
                ? session.getUser2Id() : session.getUser1Id();
        dto.setTargetUserId(targetUserId);

        // 获取对方用户信息
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser != null) {
            dto.setTargetUsername(targetUser.getUsername());
            dto.setTargetAvatar(targetUser.getAvatar());
        }

        // 获取对方认证信息（学院）
        LambdaQueryWrapper<UserAuth> authWrapper = new LambdaQueryWrapper<>();
        authWrapper.eq(UserAuth::getUserId, targetUserId);
        UserAuth targetAuth = userAuthMapper.selectOne(authWrapper);
        if (targetAuth != null && targetAuth.getAuthStatus() == AUTH_STATUS_AUTHENTICATED) {
            dto.setTargetCollege(targetAuth.getCollege());
        }

        // 计算未读消息数
        LambdaQueryWrapper<ChatMessage> unreadWrapper = new LambdaQueryWrapper<>();
        unreadWrapper.eq(ChatMessage::getSessionId, session.getId())
                .eq(ChatMessage::getReceiverId, currentUserId)
                .eq(ChatMessage::getIsRead, READ_NO);
        int unreadCount = Math.toIntExact(chatMessageMapper.selectCount(unreadWrapper));
        dto.setUnreadCount(unreadCount);

        return dto;
    }

    /**
     * 构建消息响应DTO
     */
    private MessageResponseDTO buildMessageResponse(ChatMessage message, Long currentUserId) {
        MessageResponseDTO dto = ChatConvert.toMessageResponse(message);

        // 设置是否为自己发送的消息
        dto.setIsSelf(message.getSenderId().equals(currentUserId));

        // 获取发送者信息
        User sender = userMapper.selectById(message.getSenderId());
        if (sender != null) {
            dto.setSenderUsername(sender.getUsername());
            dto.setSenderAvatar(sender.getAvatar());
        }

        return dto;
    }
}
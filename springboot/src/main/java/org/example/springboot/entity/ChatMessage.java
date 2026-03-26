package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 聊天消息实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chat_message")
@Schema(description = "聊天消息实体类")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "会话ID")
    @TableField("session_id")
    private Long sessionId;

    @Schema(description = "发送者ID")
    @TableField("sender_id")
    private Long senderId;

    @Schema(description = "接收者ID")
    @TableField("receiver_id")
    private Long receiverId;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型：1文本 2图片")
    @TableField("msg_type")
    private Integer msgType;

    @Schema(description = "是否已读：0否 1是")
    @TableField("is_read")
    private Integer isRead;

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}

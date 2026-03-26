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
 * 聊天会话实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chat_session")
@Schema(description = "聊天会话实体类")
public class ChatSession {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户1 ID")
    @TableField("user1_id")
    private Long user1Id;

    @Schema(description = "用户2 ID")
    @TableField("user2_id")
    private Long user2Id;

    @Schema(description = "最后一条消息")
    @TableField("last_message")
    private String lastMessage;

    @Schema(description = "最后消息时间")
    @TableField("last_time")
    private LocalDateTime lastTime;

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}

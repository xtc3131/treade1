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
 * 用户反馈实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("feedback")
@Schema(description = "用户反馈实体类")
public class Feedback {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "类型：1配送问题 2支付问题 3认证问题 4举报 5其他")
    private Integer type;

    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "截图URL列表(JSON数组)")
    private String images;

    @Schema(description = "状态：0待处理 1处理中 2已处理")
    private Integer status;

    @Schema(description = "管理员回复")
    private String reply;

    @Schema(description = "回复时间")
    @TableField("reply_time")
    private LocalDateTime replyTime;

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}

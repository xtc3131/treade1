package org.example.springboot.service.convert;

import org.example.springboot.dto.command.UserAuthSubmitDTO;
import org.example.springboot.dto.response.UserAuthResponseDTO;
import org.example.springboot.entity.UserAuth;
import org.example.springboot.enums.AuthStatus;
import org.example.springboot.enums.IdentityType;

/**
 * 用户认证转换工具类
 */
public class UserAuthConvert {

    private UserAuthConvert() {
    }

    /**
     * 提交命令转实体
     */
    public static UserAuth submitDtoToEntity(UserAuthSubmitDTO dto, Long userId) {
        UserAuth entity = new UserAuth();
        entity.setUserId(userId);
        entity.setStudentNo(dto.getStudentNo());
        entity.setRealName(dto.getRealName());
        entity.setCollege(dto.getCollege());
        entity.setGrade(dto.getGrade());
        entity.setIdentityType(dto.getIdentityType());
        entity.setAuthStatus(AuthStatus.PENDING.getCode());
        return entity;
    }

    /**
     * 实体转响应DTO
     */
    public static UserAuthResponseDTO entityToResponse(UserAuth entity) {
        if (entity == null) {
            return null;
        }
        return UserAuthResponseDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .studentNo(entity.getStudentNo())
                .realName(entity.getRealName())
                .college(entity.getCollege())
                .grade(entity.getGrade())
                .identityType(entity.getIdentityType())
                .identityTypeDesc(IdentityType.fromCode(entity.getIdentityType()).getDesc())
                .authStatus(entity.getAuthStatus())
                .authStatusDesc(AuthStatus.fromCode(entity.getAuthStatus()).getDesc())
                .rejectReason(entity.getRejectReason())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }

    /**
     * 实体转响应DTO（带用户名）
     */
    public static UserAuthResponseDTO entityToResponse(UserAuth entity, String username) {
        UserAuthResponseDTO response = entityToResponse(entity);
        if (response != null) {
            response.setUsername(username);
        }
        return response;
    }
}

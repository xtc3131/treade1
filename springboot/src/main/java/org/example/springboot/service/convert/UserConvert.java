package org.example.springboot.service.convert;

import org.example.springboot.dto.command.AdminUserCreateCommandDTO;
import org.example.springboot.dto.command.UserRegisterCommandDTO;
import org.example.springboot.dto.command.UserUpdateCommandDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.dto.response.UserLoginResponseDTO;
import org.example.springboot.entity.User;
import org.example.springboot.enums.UserStatus;
import org.example.springboot.enums.UserType;

import java.time.LocalDateTime;

/**
 * 用户转换类
 * @author system
 */
public class UserConvert {

    /**
     * 注册命令DTO转换为User实体
     * @param registerDTO 注册命令DTO
     * @param encodedPassword 加密后的密码
     * @return User实体
     */
    public static User registerCommandToEntity(UserRegisterCommandDTO registerDTO, String encodedPassword) {
        return User.builder()
                .username(registerDTO.getUsername())
                .email(registerDTO.getEmail())
                .password(encodedPassword)
                .phone(registerDTO.getPhone())
                .userType(UserType.USER.getCode())
                .status(UserStatus.ACTIVE.getCode())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
    }

    /**
     * 管理员创建用户命令DTO转换为User实体
     * @param createDTO 管理员创建用户命令DTO
     * @param encodedPassword 加密后的密码
     * @return User实体
     */
    public static User adminCreateCommandToEntity(AdminUserCreateCommandDTO createDTO, String encodedPassword) {
        return User.builder()
                .username(createDTO.getUsername())
                .email(createDTO.getEmail())
                .password(encodedPassword)
                .phone(createDTO.getPhone())
                .userType(createDTO.getUserType())
                .status(createDTO.getStatus() != null ? createDTO.getStatus() : UserStatus.ACTIVE.getCode())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
    }

    /**
     * User实体转换为详情响应DTO
     * @param user User实体
     * @return 用户详情响应DTO
     */
    public static UserDetailResponseDTO entityToDetailResponse(User user) {
        return UserDetailResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .userType(user.getUserType())
                .status(user.getStatus())
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
                .build();
    }

    /**
     * 构建登录响应DTO
     * @param token JWT令牌
     * @param userInfo 用户信息
     * @return 登录响应DTO
     */
    public static UserLoginResponseDTO buildLoginResponse(String token, UserDetailResponseDTO userInfo) {
        return UserLoginResponseDTO.builder()
                .userInfo(userInfo)
                .token(token)
                .userType(userInfo.getUserType())
                .build();
    }

    /**
     * 将更新命令DTO的字段应用到User实体
     * @param user User实体
     * @param updateDTO 更新命令DTO
     */
    public static void applyUpdateCommandToEntity(User user, UserUpdateCommandDTO updateDTO) {
        if (updateDTO.getEmail() != null) {
            user.setEmail(updateDTO.getEmail());
        }
        if (updateDTO.getPhone() != null) {
            user.setPhone(updateDTO.getPhone());
        }
        if (updateDTO.getAvatar() != null) {
            user.setAvatar(updateDTO.getAvatar());
        }
        user.setUpdateTime(LocalDateTime.now());
    }
}

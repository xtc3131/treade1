package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.AuthReviewDTO;
import org.example.springboot.dto.command.UserAuthSubmitDTO;
import org.example.springboot.dto.response.UserAuthResponseDTO;
import org.example.springboot.entity.User;
import org.example.springboot.entity.UserAuth;
import org.example.springboot.enums.AuthStatus;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.exception.ServiceException;
import org.example.springboot.mapper.UserAuthMapper;
import org.example.springboot.mapper.UserMapper;
import org.example.springboot.service.convert.UserAuthConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户认证业务服务
 */
@Slf4j
@Service
public class UserAuthService {

    @Resource
    private UserAuthMapper userAuthMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 提交校园认证申请
     */
    @Transactional(rollbackFor = Exception.class)
    public UserAuthResponseDTO submitAuth(Long userId, UserAuthSubmitDTO submitDTO) {
        try {
            // 检查用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }

            // 检查是否已有认证记录
            LambdaQueryWrapper<UserAuth> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserAuth::getUserId, userId);
            UserAuth existAuth = userAuthMapper.selectOne(queryWrapper);

            if (existAuth != null) {
                // 已有记录，检查状态
                if (AuthStatus.AUTHENTICATED.getCode().equals(existAuth.getAuthStatus())) {
                    throw new BusinessException("您已通过认证，无需重复提交");
                }
                if (AuthStatus.PENDING.getCode().equals(existAuth.getAuthStatus())) {
                    throw new BusinessException("您有待审核的认证申请，请耐心等待");
                }
                // 认证失败状态，允许重新提交
                existAuth.setStudentNo(submitDTO.getStudentNo());
                existAuth.setRealName(submitDTO.getRealName());
                existAuth.setCollege(submitDTO.getCollege());
                existAuth.setGrade(submitDTO.getGrade());
                existAuth.setIdentityType(submitDTO.getIdentityType());
                existAuth.setAuthStatus(AuthStatus.PENDING.getCode());
                existAuth.setRejectReason(null);
                existAuth.setUpdateTime(LocalDateTime.now());
                userAuthMapper.updateById(existAuth);
                log.info("用户重新提交认证申请: userId={}", userId);
                return UserAuthConvert.entityToResponse(existAuth, user.getUsername());
            }

            // 新建认证记录
            UserAuth userAuth = UserAuthConvert.submitDtoToEntity(submitDTO, userId);
            userAuthMapper.insert(userAuth);
            log.info("用户提交认证申请: userId={}", userId);
            return UserAuthConvert.entityToResponse(userAuth, user.getUsername());

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("提交认证申请失败: userId={}", userId, e);
            throw new ServiceException("提交认证申请失败，请稍后重试");
        }
    }

    /**
     * 获取当前用户认证状态
     */
    public UserAuthResponseDTO getAuthStatus(Long userId) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }

            LambdaQueryWrapper<UserAuth> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserAuth::getUserId, userId);
            UserAuth userAuth = userAuthMapper.selectOne(queryWrapper);

            if (userAuth == null) {
                // 未提交过认证，返回未认证状态
                return UserAuthResponseDTO.builder()
                        .userId(userId)
                        .username(user.getUsername())
                        .authStatus(AuthStatus.NOT_AUTHENTICATED.getCode())
                        .authStatusDesc(AuthStatus.NOT_AUTHENTICATED.getDesc())
                        .build();
            }

            return UserAuthConvert.entityToResponse(userAuth, user.getUsername());

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取认证状态失败: userId={}", userId, e);
            throw new ServiceException("获取认证状态失败，请稍后重试");
        }
    }

    /**
     * 获取待审核认证列表（管理员）
     */
    public Page<UserAuthResponseDTO> getPendingAuthList(Long current, Long size) {
        try {
            Page<UserAuth> page = new Page<>(current, size);
            LambdaQueryWrapper<UserAuth> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserAuth::getAuthStatus, AuthStatus.PENDING.getCode());
            queryWrapper.orderByAsc(UserAuth::getCreateTime);

            Page<UserAuth> authPage = userAuthMapper.selectPage(page, queryWrapper);

            Page<UserAuthResponseDTO> resultPage = new Page<>(authPage.getCurrent(), authPage.getSize(), authPage.getTotal());
            List<UserAuthResponseDTO> records = authPage.getRecords().stream()
                    .map(auth -> {
                        User user = userMapper.selectById(auth.getUserId());
                        String username = user != null ? user.getUsername() : "未知用户";
                        return UserAuthConvert.entityToResponse(auth, username);
                    })
                    .toList();
            resultPage.setRecords(records);

            return resultPage;

        } catch (Exception e) {
            log.error("获取待审核认证列表失败", e);
            throw new ServiceException("获取待审核列表失败，请稍后重试");
        }
    }

    /**
     * 审核认证申请（管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public UserAuthResponseDTO reviewAuth(Long authId, AuthReviewDTO reviewDTO) {
        try {
            UserAuth userAuth = userAuthMapper.selectById(authId);
            if (userAuth == null) {
                throw new BusinessException("认证记录不存在");
            }

            if (!AuthStatus.PENDING.getCode().equals(userAuth.getAuthStatus())) {
                throw new BusinessException("该认证申请已被处理");
            }

            if (reviewDTO.getApproved()) {
                // 通过认证
                userAuth.setAuthStatus(AuthStatus.AUTHENTICATED.getCode());
                userAuth.setRejectReason(null);
            } else {
                // 拒绝认证
                if (reviewDTO.getRejectReason() == null || reviewDTO.getRejectReason().isBlank()) {
                    throw new BusinessException("拒绝认证时必须填写拒绝原因");
                }
                userAuth.setAuthStatus(AuthStatus.REJECTED.getCode());
                userAuth.setRejectReason(reviewDTO.getRejectReason());
            }

            userAuth.setUpdateTime(LocalDateTime.now());
            userAuthMapper.updateById(userAuth);

            User user = userMapper.selectById(userAuth.getUserId());
            String username = user != null ? user.getUsername() : "未知用户";

            log.info("审核认证申请: authId={}, approved={}", authId, reviewDTO.getApproved());
            return UserAuthConvert.entityToResponse(userAuth, username);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("审核认证申请失败: authId={}", authId, e);
            throw new ServiceException("审核认证申请失败，请稍后重试");
        }
    }
}

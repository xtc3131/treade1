package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.AddressCreateDTO;
import org.example.springboot.dto.command.AddressUpdateDTO;
import org.example.springboot.dto.response.AddressResponseDTO;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.service.UserAddressService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址控制器
 */
@Tag(name = "收货地址管理")
@RestController
@Slf4j
@RequestMapping("/address")
public class UserAddressController {

    @Resource
    private UserAddressService userAddressService;

    /**
     * 新增收货地址
     */
    @Operation(summary = "新增收货地址")
    @PostMapping
    public Result<AddressResponseDTO> createAddress(@Valid @RequestBody AddressCreateDTO createDTO) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            log.info("新增收货地址: userId={}", currentUser.getId());
            AddressResponseDTO response = userAddressService.createAddress(currentUser.getId(), createDTO);
            return Result.success(response);
        } catch (Exception e) {
            log.error("新增收货地址失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新收货地址
     */
    @Operation(summary = "更新收货地址")
    @PutMapping("/{id}")
    public Result<AddressResponseDTO> updateAddress(
            @Parameter(description = "地址ID") @PathVariable Long id,
            @Valid @RequestBody AddressUpdateDTO updateDTO) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            updateDTO.setId(id);
            log.info("更新收货地址: userId={}, addressId={}", currentUser.getId(), id);
            AddressResponseDTO response = userAddressService.updateAddress(currentUser.getId(), updateDTO);
            return Result.success(response);
        } catch (Exception e) {
            log.error("更新收货地址失败: addressId={}", id, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除收货地址
     */
    @Operation(summary = "删除收货地址")
    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(@Parameter(description = "地址ID") @PathVariable Long id) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            log.info("删除收货地址: userId={}, addressId={}", currentUser.getId(), id);
            userAddressService.deleteAddress(currentUser.getId(), id);
            return Result.success(null);
        } catch (Exception e) {
            log.error("删除收货地址失败: addressId={}", id, e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户地址列表
     */
    @Operation(summary = "获取用户地址列表")
    @GetMapping("/list")
    public Result<List<AddressResponseDTO>> getAddressList() {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            log.info("获取地址列表: userId={}", currentUser.getId());
            List<AddressResponseDTO> response = userAddressService.getAddressList(currentUser.getId());
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取地址列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 设为默认地址
     */
    @Operation(summary = "设为默认地址")
    @PutMapping("/{id}/default")
    public Result<AddressResponseDTO> setDefaultAddress(@Parameter(description = "地址ID") @PathVariable Long id) {
        try {
            UserDetailResponseDTO currentUser = (UserDetailResponseDTO) JwtTokenUtils.getCurrentUser();
            if (currentUser == null) {
                return Result.error("未登录或登录已过期");
            }

            log.info("设置默认地址: userId={}, addressId={}", currentUser.getId(), id);
            AddressResponseDTO response = userAddressService.setDefaultAddress(currentUser.getId(), id);
            return Result.success(response);
        } catch (Exception e) {
            log.error("设置默认地址失败: addressId={}", id, e);
            return Result.error(e.getMessage());
        }
    }
}

package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.AddressCreateDTO;
import org.example.springboot.dto.command.AddressUpdateDTO;
import org.example.springboot.dto.response.AddressResponseDTO;
import org.example.springboot.entity.UserAddress;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.exception.ServiceException;
import org.example.springboot.mapper.UserAddressMapper;
import org.example.springboot.service.convert.AddressConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 收货地址业务服务
 */
@Slf4j
@Service
public class UserAddressService {

    @Resource
    private UserAddressMapper userAddressMapper;

    /**
     * 新增收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public AddressResponseDTO createAddress(Long userId, AddressCreateDTO createDTO) {
        try {
            // 如果设为默认地址，先取消其他默认地址
            if (createDTO.getIsDefault() != null && createDTO.getIsDefault() == 1) {
                cancelOtherDefaultAddress(userId);
            }

            UserAddress address = AddressConvert.createDtoToEntity(createDTO, userId);
            userAddressMapper.insert(address);

            log.info("新增收货地址: userId={}, addressId={}", userId, address.getId());
            return AddressConvert.entityToResponse(address);

        } catch (Exception e) {
            log.error("新增收货地址失败: userId={}", userId, e);
            throw new ServiceException("新增收货地址失败，请稍后重试");
        }
    }

    /**
     * 更新收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public AddressResponseDTO updateAddress(Long userId, AddressUpdateDTO updateDTO) {
        try {
            UserAddress address = userAddressMapper.selectById(updateDTO.getId());
            if (address == null) {
                throw new BusinessException("地址不存在");
            }

            // 验证地址归属
            if (!address.getUserId().equals(userId)) {
                throw new BusinessException("无权操作此地址");
            }

            // 如果设为默认地址，先取消其他默认地址
            if (updateDTO.getIsDefault() != null && updateDTO.getIsDefault() == 1) {
                cancelOtherDefaultAddress(userId);
            }

            AddressConvert.updateDtoToEntity(updateDTO, address);
            userAddressMapper.updateById(address);

            log.info("更新收货地址: userId={}, addressId={}", userId, address.getId());
            return AddressConvert.entityToResponse(address);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新收货地址失败: userId={}, addressId={}", userId, updateDTO.getId(), e);
            throw new ServiceException("更新收货地址失败，请稍后重试");
        }
    }

    /**
     * 删除收货地址
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        try {
            UserAddress address = userAddressMapper.selectById(addressId);
            if (address == null) {
                throw new BusinessException("地址不存在");
            }

            // 验证地址归属
            if (!address.getUserId().equals(userId)) {
                throw new BusinessException("无权操作此地址");
            }

            userAddressMapper.deleteById(addressId);
            log.info("删除收货地址: userId={}, addressId={}", userId, addressId);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除收货地址失败: userId={}, addressId={}", userId, addressId, e);
            throw new ServiceException("删除收货地址失败，请稍后重试");
        }
    }

    /**
     * 获取用户地址列表
     */
    public List<AddressResponseDTO> getAddressList(Long userId) {
        try {
            LambdaQueryWrapper<UserAddress> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserAddress::getUserId, userId);
            queryWrapper.orderByDesc(UserAddress::getIsDefault);
            queryWrapper.orderByDesc(UserAddress::getCreateTime);

            List<UserAddress> addressList = userAddressMapper.selectList(queryWrapper);
            return addressList.stream()
                    .map(AddressConvert::entityToResponse)
                    .toList();

        } catch (Exception e) {
            log.error("获取地址列表失败: userId={}", userId, e);
            throw new ServiceException("获取地址列表失败，请稍后重试");
        }
    }

    /**
     * 设为默认地址
     */
    @Transactional(rollbackFor = Exception.class)
    public AddressResponseDTO setDefaultAddress(Long userId, Long addressId) {
        try {
            UserAddress address = userAddressMapper.selectById(addressId);
            if (address == null) {
                throw new BusinessException("地址不存在");
            }

            // 验证地址归属
            if (!address.getUserId().equals(userId)) {
                throw new BusinessException("无权操作此地址");
            }

            // 取消其他默认地址
            cancelOtherDefaultAddress(userId);

            // 设置当前地址为默认
            address.setIsDefault(1);
            userAddressMapper.updateById(address);

            log.info("设置默认地址: userId={}, addressId={}", userId, addressId);
            return AddressConvert.entityToResponse(address);

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("设置默认地址失败: userId={}, addressId={}", userId, addressId, e);
            throw new ServiceException("设置默认地址失败，请稍后重试");
        }
    }

    /**
     * 取消用户其他默认地址
     */
    private void cancelOtherDefaultAddress(Long userId) {
        LambdaUpdateWrapper<UserAddress> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserAddress::getUserId, userId);
        updateWrapper.eq(UserAddress::getIsDefault, 1);
        updateWrapper.set(UserAddress::getIsDefault, 0);
        userAddressMapper.update(null, updateWrapper);
    }
}

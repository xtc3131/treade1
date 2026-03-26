package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.common.Result;
import org.example.springboot.dto.command.OrderCancelDTO;
import org.example.springboot.dto.command.OrderCreateDTO;
import org.example.springboot.dto.response.OrderResponseDTO;
import org.example.springboot.service.OrderService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/order")
@Tag(name = "订单管理")
public class OrderController {

    @Resource
    private OrderService orderService;

    // ==================== 用户端接口 ====================

    @Operation(summary = "创建订单")
    @PostMapping("/create")
    public Result<OrderResponseDTO> createOrder(@Valid @RequestBody OrderCreateDTO createDTO) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("创建订单: userId={}, goodsId={}", userId, createDTO.getGoodsId());
        OrderResponseDTO response = orderService.createOrder(userId, createDTO);
        return Result.success(response);
    }

    @Operation(summary = "支付订单")
    @PostMapping("/pay/{id}")
    public Result<OrderResponseDTO> payOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Parameter(description = "支付方式：1微信 2支付宝") @RequestParam Integer payType) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("支付订单: userId={}, orderId={}, payType={}", userId, id, payType);
        OrderResponseDTO response = orderService.payOrder(userId, id, payType);
        return Result.success(response);
    }

    @Operation(summary = "确认收货")
    @PostMapping("/receive/{id}")
    public Result<OrderResponseDTO> receiveOrder(
            @Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("确认收货: userId={}, orderId={}", userId, id);
        OrderResponseDTO response = orderService.receiveOrder(userId, id);
        return Result.success(response);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/cancel/{id}")
    public Result<OrderResponseDTO> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestBody(required = false) OrderCancelDTO cancelDTO) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        log.info("取消订单: userId={}, orderId={}", userId, id);
        OrderResponseDTO response = orderService.cancelOrder(userId, id, cancelDTO);
        return Result.success(response);
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<OrderResponseDTO> getOrderDetail(
            @Parameter(description = "订单ID") @PathVariable Long id) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        OrderResponseDTO response = orderService.getOrderById(userId, id);
        return Result.success(response);
    }


    @Operation(summary = "获取我的购买订单列表")
    @GetMapping("/buy/page")
    public Result<Page<OrderResponseDTO>> getBuyerOrders(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        Page<OrderResponseDTO> page = orderService.getBuyerOrders(userId, current, size, status);
        return Result.success(page);
    }

    @Operation(summary = "获取我的出售订单列表")
    @GetMapping("/sell/page")
    public Result<Page<OrderResponseDTO>> getSellerOrders(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        Page<OrderResponseDTO> page = orderService.getSellerOrders(userId, current, size, status);
        return Result.success(page);
    }

    // ==================== 管理端接口 ====================

    @Operation(summary = "管理端获取订单列表")
    @GetMapping("/admin/page")
    public Result<Page<OrderResponseDTO>> getAdminOrders(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "配送方式") @RequestParam(required = false) Integer deliveryType,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        Page<OrderResponseDTO> page = orderService.getAdminOrders(current, size, status, deliveryType, keyword);
        return Result.success(page);
    }
}

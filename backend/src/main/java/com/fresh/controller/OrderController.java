package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.service.impl.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "订单模块")
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @ApiOperation("用户创建订单")
    @PostMapping("/api/user/orders")
    public R<Map<String, Object>> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long addressId = Long.valueOf(body.get("addressId").toString());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        return R.ok(orderService.createOrder(userId, addressId, items));
    }

    @ApiOperation("用户订单列表")
    @GetMapping("/api/user/orders")
    public R<Map<String, Object>> userOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(orderService.getUserOrders(userId, page, size, status));
    }

    @ApiOperation("用户确认收货")
    @PutMapping("/api/user/orders/{id}/receive")
    public R<Void> receive(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.userConfirmReceive(userId, id);
        return R.ok();
    }

    @ApiOperation("用户取消订单")
    @PutMapping("/api/user/orders/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.userCancelOrder(userId, id);
        return R.ok();
    }

    @ApiOperation("商家订单列表")
    @GetMapping("/api/merchant/orders")
    public R<Map<String, Object>> merchantOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.ok(orderService.getMerchantOrders(merchantId, page, size, status));
    }

    @ApiOperation("商家发货")
    @PutMapping("/api/merchant/orders/{id}/ship")
    public R<Void> ship(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        orderService.merchantShip(merchantId, id);
        return R.ok();
    }
}

package com.fresh.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.common.result.R;
import com.fresh.entity.*;
import com.fresh.mapper.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "管理员看板")
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    public AdminDashboardController(UserMapper userMapper, MerchantMapper merchantMapper, 
                                    ProductMapper productMapper, OrderMapper orderMapper) {
        this.userMapper = userMapper;
        this.merchantMapper = merchantMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
    }

    @ApiOperation("获取看板统计数据")
    @GetMapping("/stats")
    public R<Map<String, Object>> getStats() {
        Map<String, Object> res = new HashMap<>();

        // 1. 系统概览数据
        long totalUsers = userMapper.selectCount(null);
        long activeMerchants = merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>().eq(Merchant::getStatus, 1));
        long onlineProducts = productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));

        // 计算GMV (本月已完成订单总额)
        LocalDateTime startOfMonth = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).with(LocalTime.MIN);
        BigDecimal monthlyGmv = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 3) // 已完成
                .ge(Order::getCreatedAt, startOfMonth))
                .stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        res.put("totalUsers", totalUsers);
        res.put("activeMerchants", activeMerchants);
        res.put("onlineProducts", onlineProducts);
        res.put("monthlyGmv", monthlyGmv);

        // 2. 待审核列表
        List<Merchant> auditMerchants = merchantMapper.selectList(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, 2)
                .orderByDesc(Merchant::getCreatedAt)
                .last("LIMIT 10"));
        
        List<Product> auditProducts = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 2)
                .orderByDesc(Product::getCreatedAt)
                .last("LIMIT 10"));

        res.put("auditMerchants", auditMerchants);
        res.put("auditProducts", auditProducts);

        return R.ok(res);
    }
}

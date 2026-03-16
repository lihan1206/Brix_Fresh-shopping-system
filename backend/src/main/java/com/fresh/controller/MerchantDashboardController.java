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

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "商家看板")
@RestController
@RequestMapping("/api/merchant/dashboard")
public class MerchantDashboardController {

    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final ProductReviewMapper productReviewMapper;

    public MerchantDashboardController(ProductMapper productMapper, OrderMapper orderMapper, ProductReviewMapper productReviewMapper) {
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.productReviewMapper = productReviewMapper;
    }

    @ApiOperation("获取商家看板统计数据")
    @GetMapping("/stats")
    public R<Map<String, Object>> getStats(HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        Map<String, Object> res = new HashMap<>();

        // 1. 今日营收 (今日已支付/待发货/已发货/已完成订单总额)
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        BigDecimal todayRevenue = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, 1, 2, 3) 
                .ge(Order::getCreatedAt, startOfDay))
                .stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. 待处理订单 (待发货)
        long pendingOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .eq(Order::getStatus, 1));

        // 3. 销售商品数 (该商家所有商品的总销量)
        List<Product> myProducts = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId));
        long totalSales = myProducts.stream().mapToLong(p -> p.getSales() != null ? p.getSales() : 0).sum();

        // 4. 店铺评分 (所有所属商品评论的平均分)
        double avgRating = 5.0;
        if (!myProducts.isEmpty()) {
            List<Long> pIds = myProducts.stream().map(Product::getId).collect(Collectors.toList());
            List<ProductReview> reviews = productReviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
                    .in(ProductReview::getProductId, pIds));
            if (!reviews.isEmpty()) {
                avgRating = reviews.stream().mapToInt(ProductReview::getRating).average().orElse(5.0);
            }
        }

        res.put("todayRevenue", todayRevenue);
        res.put("pendingOrders", pendingOrders);
        res.put("totalSales", totalSales);
        res.put("shopRating", Math.round(avgRating * 10.0) / 10.0);

        return R.ok(res);
    }
}

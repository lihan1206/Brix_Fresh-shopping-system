package com.fresh.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.common.exception.BusinessException;
import com.fresh.common.result.R;
import com.fresh.entity.Order;
import com.fresh.entity.OrderItem;
import com.fresh.entity.ProductReview;
import com.fresh.mapper.OrderItemMapper;
import com.fresh.mapper.OrderMapper;
import com.fresh.mapper.ProductReviewMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "评论模块")
@RestController
public class ReviewController {

    private final ProductReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    public ReviewController(ProductReviewMapper reviewMapper, OrderMapper orderMapper, OrderItemMapper orderItemMapper) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
    }

    @ApiOperation("获取商品评论列表")
    @GetMapping("/api/public/products/{productId}/reviews")
    public R<List<ProductReview>> list(@PathVariable Long productId) {
        return R.ok(reviewMapper.selectList(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getProductId, productId)
                .orderByDesc(ProductReview::getCreatedAt)));
    }

    @ApiOperation("提交评论")
    @PostMapping("/api/user/reviews")
    public R<Void> submit(@RequestBody ProductReview review, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 业务校验：必须提供订单ID，且该订单属于用户、已完成并包含该商品
        if (review.getOrderId() == null) {
            throw new BusinessException("订单ID不能为空");
        }

        Order order = orderMapper.selectById(review.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != 3) {
            throw new BusinessException("只有在交易完成后才能评价");
        }

        Long itemCount = orderItemMapper.selectCount(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, review.getOrderId())
                .eq(OrderItem::getProductId, review.getProductId()));

        if (itemCount == 0) {
            throw new BusinessException("该订单中不包含此商品");
        }

        // 重复评论校验
        Long existingCount = reviewMapper.selectCount(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getOrderId, review.getOrderId())
                .eq(ProductReview::getProductId, review.getProductId()));
        if (existingCount > 0) {
            throw new BusinessException("您已经评价过该商品了");
        }

        review.setUserId(userId);
        reviewMapper.insert(review);
        return R.ok();
    }

    @ApiOperation("查询指定订单项的评论")
    @GetMapping("/api/user/reviews/check")
    public R<ProductReview> check(@RequestParam Long orderId, @RequestParam Long productId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ProductReview review = reviewMapper.selectOne(new LambdaQueryWrapper<ProductReview>()
                .eq(ProductReview::getOrderId, orderId)
                .eq(ProductReview::getProductId, productId)
                .eq(ProductReview::getUserId, userId));
        return R.ok(review);
    }
}

package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.common.exception.BusinessException;
import com.fresh.entity.*;
import com.fresh.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final ProductReviewMapper reviewMapper;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, CartMapper cartMapper, ProductMapper productMapper, AddressMapper addressMapper, ProductReviewMapper reviewMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
        this.addressMapper = addressMapper;
        this.reviewMapper = reviewMapper;
    }

    @Transactional
    public Map<String, Object> createOrder(Long userId, Long addressId, List<Map<String, Object>> items) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }
        if (items == null || items.isEmpty()) {
            throw new BusinessException("购物车为空");
        }
        // 按商家分组
        Map<Long, List<Map<String, Object>>> byMerchant = new HashMap<>();
        for (Map<String, Object> item : items) {
            Long productId = Long.valueOf(item.get("productId").toString());
            Product product = productMapper.selectById(productId);
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品 " + productId + " 不存在或已下架");
            }
            int qty = Integer.parseInt(item.getOrDefault("quantity", 1).toString());
            if (product.getStock() < qty) {
                throw new BusinessException("商品 [" + product.getName() + "] 库存不足");
            }
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("product", product);
            itemMap.put("quantity", qty);
            byMerchant.computeIfAbsent(product.getMerchantId(), k -> new ArrayList<>())
                    .add(itemMap);
        }
        List<String> orderNos = new ArrayList<>();
        for (Map.Entry<Long, List<Map<String, Object>>> entry : byMerchant.entrySet()) {
            Long merchantId = entry.getKey();
            List<Map<String, Object>> mItems = entry.getValue();
            String orderNo = generateOrderNo();
            BigDecimal total = BigDecimal.ZERO;
            // 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUserId(userId);
            order.setMerchantId(merchantId);
            order.setAddressId(addressId);
            order.setStatus(1); // 直接待发货（模拟支付成功）
            order.setPayTime(LocalDateTime.now());
            // 计算金额并创建明细
            List<OrderItem> orderItems = new ArrayList<>();
            for (Map<String, Object> mItem : mItems) {
                Product p = (Product) mItem.get("product");
                int qty = (int) mItem.get("quantity");
                BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(qty));
                total = total.add(subtotal);
                OrderItem oi = new OrderItem();
                oi.setProductId(p.getId());
                oi.setProductName(p.getName());
                oi.setProductImage(p.getImage());
                oi.setPrice(p.getPrice());
                oi.setQuantity(qty);
                oi.setSubtotal(subtotal);
                orderItems.add(oi);
                // 扣减库存
                p.setStock(p.getStock() - qty);
                p.setSales(p.getSales() + qty);
                productMapper.updateById(p);
            }
            order.setTotalAmount(total);
            orderMapper.insert(order);
            for (OrderItem oi : orderItems) {
                oi.setOrderId(order.getId());
                orderItemMapper.insert(oi);
            }
            // 清除对应购物车记录
            for (Map<String, Object> mItem : mItems) {
                Product p = (Product) mItem.get("product");
                cartMapper.delete(new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId).eq(Cart::getProductId, p.getId()));
            }
            orderNos.add(orderNo);
            log.info("用户[{}]创建订单[{}]成功，金额:{}", userId, orderNo, total);
        }
        return Collections.singletonMap("orderNos", orderNos);
    }

    public Map<String, Object> getUserOrders(Long userId, int page, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId);
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreatedAt);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> pageResult =
                orderMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", pageResult.getRecords().stream().map(this::buildOrderVO).collect(Collectors.toList()));
        map.put("total", pageResult.getTotal());
        return map;
    }

    public Map<String, Object> getMerchantOrders(Long merchantId, int page, int size, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId);
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreatedAt);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> pageResult =
                orderMapper.selectPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", pageResult.getRecords().stream().map(this::buildOrderVO).collect(Collectors.toList()));
        map.put("total", pageResult.getTotal());
        return map;
    }

    @Transactional
    public void merchantShip(Long merchantId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getMerchantId().equals(merchantId)) {
            throw new BusinessException("订单不存在或无权操作");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("当前订单状态不能发货");
        }
        order.setStatus(2);
        order.setShipTime(LocalDateTime.now());
        orderMapper.updateById(order);
        log.info("商家[{}]发货订单[{}]", merchantId, orderId);
    }

    @Transactional
    public void userConfirmReceive(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("订单未发货，无法确认收货");
        }
        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Transactional
    public void userCancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("只有待发货的订单才能取消");
        }
        order.setStatus(4);
        orderMapper.updateById(order);
        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null) {
                p.setStock(p.getStock() + item.getQuantity());
                p.setSales(Math.max(0, p.getSales() - item.getQuantity()));
                productMapper.updateById(p);
            }
        }
    }

    private Map<String, Object> buildOrderVO(Order o) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", o.getId());
        vo.put("orderNo", o.getOrderNo());
        vo.put("totalAmount", o.getTotalAmount());
        vo.put("status", o.getStatus());
        vo.put("payTime", o.getPayTime());
        vo.put("shipTime", o.getShipTime());
        vo.put("receiveTime", o.getReceiveTime());
        vo.put("createdAt", o.getCreatedAt());
        vo.put("merchantId", o.getMerchantId());
        // 包含完整地址信息
        if (o.getAddressId() != null) {
            vo.put("address", addressMapper.selectById(o.getAddressId()));
        }
        // 订单明细
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, o.getId()));
        for (OrderItem item : items) {
            Long count = reviewMapper.selectCount(new LambdaQueryWrapper<ProductReview>()
                    .eq(ProductReview::getOrderId, o.getId())
                    .eq(ProductReview::getProductId, item.getProductId()));
            item.setIsReviewed(count > 0);
        }
        vo.put("items", items);
        return vo;
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000));
    }
}

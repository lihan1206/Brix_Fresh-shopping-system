package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final MerchantMapper merchantMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderMapper orderMapper;

    public ProductService(ProductMapper productMapper, CategoryMapper categoryMapper, MerchantMapper merchantMapper, OrderItemMapper orderItemMapper, OrderMapper orderMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
        this.merchantMapper = merchantMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderMapper = orderMapper;
    }

    // =================== 公开接口 ===================

    public Map<String, Object> listProducts(int page, int size, Long categoryId, String keyword,
                                            BigDecimal minPrice, BigDecimal maxPrice, Integer freshness, String sortBy) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1); // 只返回上架商品
        if (categoryId != null) wrapper.eq(Product::getCategoryId, categoryId);
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Product::getName, keyword).or().like(Product::getDescription, keyword);
        if (minPrice != null) wrapper.ge(Product::getPrice, minPrice);
        if (maxPrice != null) wrapper.le(Product::getPrice, maxPrice);
        if (freshness != null) wrapper.eq(Product::getFreshness, freshness);
        if ("price_asc".equals(sortBy)) wrapper.orderByAsc(Product::getPrice);
        else if ("price_desc".equals(sortBy)) wrapper.orderByDesc(Product::getPrice);
        else if ("sales".equals(sortBy)) wrapper.orderByDesc(Product::getSales);
        else wrapper.orderByDesc(Product::getCreatedAt);

        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);
        List<Map<String, Object>> records = pageResult.getRecords().stream()
                .map(this::buildProductVO)
                .collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", pageResult.getTotal());
        result.put("pages", pageResult.getPages());
        return result;
    }

    public Map<String, Object> getProductDetail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        Map<String, Object> vo = buildProductVO(product);
        // 追加商家信息
        Merchant merchant = merchantMapper.selectById(product.getMerchantId());
        if (merchant != null) {
            vo.put("shopName", merchant.getShopName());
            vo.put("shopDesc", merchant.getShopDesc());
        }
        return vo;
    }

    public List<Map<String, Object>> getRecommended(Long userId, int limit) {
        // 基于用户历史订单品类推荐
        List<Long> orderedProductIds = new ArrayList<>();
        if (userId != null) {
            List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .eq(Order::getUserId, userId).last("LIMIT 20"));
            if (!orders.isEmpty()) {
                List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
                List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds));
                orderedProductIds = items.stream().map(OrderItem::getProductId).collect(Collectors.toList());
            }
        }
        // 同类别推荐（若无历史记录则推荐热销）
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales)
                .last("LIMIT " + limit);
        if (!orderedProductIds.isEmpty()) {
            // 获取已购商品的分类
            List<Product> boughtProducts = productMapper.selectBatchIds(orderedProductIds);
            Set<Long> categoryIds = boughtProducts.stream().map(Product::getCategoryId).collect(Collectors.toSet());
            wrapper = new LambdaQueryWrapper<Product>()
                    .eq(Product::getStatus, 1)
                    .in(Product::getCategoryId, categoryIds)
                    .notIn(Product::getId, orderedProductIds)
                    .orderByDesc(Product::getSales)
                    .last("LIMIT " + limit);
        }
        return productMapper.selectList(wrapper).stream().map(this::buildProductVO).collect(Collectors.toList());
    }

    // =================== 商家接口 ===================

    public Map<String, Object> merchantListProducts(Long merchantId, int page, int size, String keyword, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId);
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Product::getName, keyword);
        if (status != null) wrapper.eq(Product::getStatus, status);
        wrapper.orderByDesc(Product::getCreatedAt);
        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords().stream().map(this::buildProductVO).collect(Collectors.toList()));
        result.put("total", pageResult.getTotal());
        return result;
    }

    @Transactional
    public Long createProduct(Long merchantId, Product product) {
        product.setMerchantId(merchantId);
        product.setStatus(2); // 商家发布后进入待审核状态
        product.setSales(0);
        productMapper.insert(product);
        log.info("商家[{}]发布新商品: {}", merchantId, product.getName());
        return product.getId();
    }

    @Transactional
    public void updateProduct(Long merchantId, Long productId, Product product) {
        Product existing = productMapper.selectById(productId);
        if (existing == null || !existing.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权限操作该商品");
        }
        product.setId(productId);
        product.setMerchantId(merchantId);
        productMapper.updateById(product);
    }

    @Transactional
    public void deleteProduct(Long merchantId, Long productId) {
        Product existing = productMapper.selectById(productId);
        if (existing == null || !existing.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权限操作该商品");
        }
        productMapper.deleteById(productId);
        log.info("商家[{}]删除商品[{}]", merchantId, productId);
    }

    // =================== 管理员接口 ===================

    public Map<String, Object> adminListProducts(int page, int size, String keyword, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>();
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Product::getName, keyword);
        if (status != null) wrapper.eq(Product::getStatus, status);
        wrapper.orderByDesc(Product::getCreatedAt);
        Page<Product> pageResult = productMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords().stream().map(this::buildProductVO).collect(Collectors.toList()));
        result.put("total", pageResult.getTotal());
        return result;
    }

    @Transactional
    public void adminSetStatus(Long productId, Integer status) {
        Product product = productMapper.selectById(productId);
        if (product == null) throw new BusinessException("商品不存在");
        product.setStatus(status);
        productMapper.updateById(product);
        log.info("管理员调整商品[{}]状态为[{}]", productId, status);
    }

    // =================== 工具方法 ===================
    private Map<String, Object> buildProductVO(Product p) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", p.getId());
        vo.put("name", p.getName());
        vo.put("description", p.getDescription());
        vo.put("image", p.getImage());
        vo.put("price", p.getPrice());
        vo.put("stock", p.getStock());
        vo.put("origin", p.getOrigin());
        vo.put("shelfLife", p.getShelfLife());
        vo.put("freshness", p.getFreshness());
        vo.put("status", p.getStatus());
        vo.put("sales", p.getSales());
        vo.put("categoryId", p.getCategoryId());
        vo.put("merchantId", p.getMerchantId());
        vo.put("createdAt", p.getCreatedAt());
        // 获取分类名称
        Category cat = categoryMapper.selectById(p.getCategoryId());
        vo.put("categoryName", cat != null ? cat.getName() : "");
        return vo;
    }
}

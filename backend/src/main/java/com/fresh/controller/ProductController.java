package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.entity.Product;
import com.fresh.service.impl.ProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Api(tags = "商品模块")
@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ============ 公开接口 ============

    @ApiOperation("商品列表（含搜索筛选）")
    @GetMapping("/api/public/products")
    public R<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer freshness,
            @RequestParam(required = false) String sortBy) {
        return R.ok(productService.listProducts(page, size, categoryId, keyword, minPrice, maxPrice, freshness, sortBy));
    }

    @ApiOperation("商品详情")
    @GetMapping("/api/public/products/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(productService.getProductDetail(id));
    }

    @ApiOperation("个性化推荐（可带用户Token）")
    @GetMapping("/api/public/products/recommended")
    public R<List<Map<String, Object>>> recommended(
            @RequestParam(defaultValue = "8") int limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(productService.getRecommended(userId, limit));
    }

    // ============ 商家接口 ============

    @ApiOperation("商家商品列表")
    @GetMapping("/api/merchant/products")
    public R<Map<String, Object>> merchantList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.ok(productService.merchantListProducts(merchantId, page, size, keyword, status));
    }

    @ApiOperation("商家发布商品")
    @PostMapping("/api/merchant/products")
    public R<Long> create(@RequestBody Product product, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.ok(productService.createProduct(merchantId, product));
    }

    @ApiOperation("商家修改商品")
    @PutMapping("/api/merchant/products/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Product product, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        productService.updateProduct(merchantId, id, product);
        return R.ok();
    }

    @ApiOperation("商家删除商品")
    @DeleteMapping("/api/merchant/products/{id}")
    public R<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        productService.deleteProduct(merchantId, id);
        return R.ok();
    }

    // ============ 管理员接口 ============

    @ApiOperation("管理员商品列表")
    @GetMapping("/api/admin/products")
    public R<Map<String, Object>> adminList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return R.ok(productService.adminListProducts(page, size, keyword, status));
    }

    @ApiOperation("管理员调整商品状态（上架/下架/审核）")
    @PutMapping("/api/admin/products/{id}/status")
    public R<Void> adminSetStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.adminSetStatus(id, status);
        return R.ok();
    }
}

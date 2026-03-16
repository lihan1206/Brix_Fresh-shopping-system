package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.service.impl.CartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "购物车模块")
@RestController
@RequestMapping("/api/user/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @ApiOperation("获取购物车列表")
    @GetMapping
    public R<List<Map<String, Object>>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(cartService.getCart(userId));
    }

    @ApiOperation("加入购物车")
    @PostMapping
    public R<Void> add(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long productId = Long.valueOf(body.get("productId").toString());
        int quantity = Integer.parseInt(body.getOrDefault("quantity", 1).toString());
        cartService.addToCart(userId, productId, quantity);
        return R.ok();
    }

    @ApiOperation("修改购物车数量")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        int quantity = Integer.parseInt(body.get("quantity").toString());
        cartService.updateQuantity(userId, id, quantity);
        return R.ok();
    }

    @ApiOperation("删除购物车商品")
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        cartService.removeFromCart(userId, id);
        return R.ok();
    }
}

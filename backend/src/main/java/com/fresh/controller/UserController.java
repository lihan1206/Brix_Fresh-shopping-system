package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.entity.Address;
import com.fresh.service.impl.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "用户模块")
@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ===== 用户个人中心 =====
    @ApiOperation("获取用户资料")
    @GetMapping("/api/user/profile")
    public R<Map<String, Object>> getProfile(HttpServletRequest request) {
        return R.ok(userService.getUserProfile((Long) request.getAttribute("userId")));
    }

    @ApiOperation("修改用户资料")
    @PutMapping("/api/user/profile")
    public R<Void> updateProfile(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        userService.updateUserProfile((Long) request.getAttribute("userId"), data);
        return R.ok();
    }

    @ApiOperation("修改密码")
    @PutMapping("/api/user/password")
    public R<Void> changePassword(@RequestBody Map<String, String> data, HttpServletRequest request) {
        userService.changePassword((Long) request.getAttribute("userId"), data.get("oldPassword"), data.get("newPassword"));
        return R.ok();
    }

    // ===== 收货地址 =====
    @ApiOperation("收货地址列表")
    @GetMapping("/api/user/addresses")
    public R<List<Address>> addresses(HttpServletRequest request) {
        return R.ok(userService.getAddresses((Long) request.getAttribute("userId")));
    }

    @ApiOperation("新增收货地址")
    @PostMapping("/api/user/addresses")
    public R<Long> addAddress(@RequestBody Address address, HttpServletRequest request) {
        return R.ok(userService.addAddress((Long) request.getAttribute("userId"), address));
    }

    @ApiOperation("修改收货地址")
    @PutMapping("/api/user/addresses/{id}")
    public R<Void> updateAddress(@PathVariable Long id, @RequestBody Address address, HttpServletRequest request) {
        userService.updateAddress((Long) request.getAttribute("userId"), id, address);
        return R.ok();
    }

    @ApiOperation("删除收货地址")
    @DeleteMapping("/api/user/addresses/{id}")
    public R<Void> deleteAddress(@PathVariable Long id, HttpServletRequest request) {
        userService.deleteAddress((Long) request.getAttribute("userId"), id);
        return R.ok();
    }

    // ===== 商家个人中心 =====
    @ApiOperation("获取商家资料")
    @GetMapping("/api/merchant/profile")
    public R<Map<String, Object>> getMerchantProfile(HttpServletRequest request) {
        return R.ok(userService.getMerchantProfile((Long) request.getAttribute("userId")));
    }

    @ApiOperation("修改商家资料")
    @PutMapping("/api/merchant/profile")
    public R<Void> updateMerchantProfile(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        userService.updateMerchantProfile((Long) request.getAttribute("userId"), data);
        return R.ok();
    }

    @ApiOperation("商家修改密码")
    @PutMapping("/api/merchant/password")
    public R<Void> changeMerchantPwd(@RequestBody Map<String, String> data, HttpServletRequest request) {
        userService.changeMerchantPassword((Long) request.getAttribute("userId"), data.get("oldPassword"), data.get("newPassword"));
        return R.ok();
    }

    // ===== 管理员个人中心 =====
    @ApiOperation("获取管理员资料")
    @GetMapping("/api/admin/profile")
    public R<Map<String, Object>> getAdminProfile(HttpServletRequest request) {
        return R.ok(userService.getAdminProfile((Long) request.getAttribute("userId")));
    }

    @ApiOperation("管理员修改密码")
    @PutMapping("/api/admin/password")
    public R<Void> changeAdminPwd(@RequestBody Map<String, String> data, HttpServletRequest request) {
        userService.changeAdminPassword((Long) request.getAttribute("userId"), data.get("oldPassword"), data.get("newPassword"));
        return R.ok();
    }

    // ===== 管理员 - 用户管理 =====
    @ApiOperation("管理员查看用户列表")
    @GetMapping("/api/admin/users")
    public R<Map<String, Object>> adminUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return R.ok(userService.adminListUsers(page, size, keyword, status));
    }

    @ApiOperation("管理员设置用户状态")
    @PutMapping("/api/admin/users/{id}/status")
    public R<Void> adminSetUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.adminSetUserStatus(id, status);
        return R.ok();
    }

    @ApiOperation("管理员删除用户")
    @DeleteMapping("/api/admin/users/{id}")
    public R<Void> adminDeleteUser(@PathVariable Long id) {
        userService.adminDeleteUser(id);
        return R.ok();
    }

    // ===== 管理员 - 商家管理 =====
    @ApiOperation("管理员查看商家列表")
    @GetMapping("/api/admin/merchants")
    public R<Map<String, Object>> adminMerchants(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return R.ok(userService.adminListMerchants(page, size, keyword, status));
    }

    @ApiOperation("管理员设置商家状态")
    @PutMapping("/api/admin/merchants/{id}/status")
    public R<Void> adminSetMerchantStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.adminSetMerchantStatus(id, status);
        return R.ok();
    }

    @ApiOperation("管理员删除商家")
    @DeleteMapping("/api/admin/merchants/{id}")
    public R<Void> adminDeleteMerchant(@PathVariable Long id) {
        userService.adminDeleteMerchant(id);
        return R.ok();
    }
}

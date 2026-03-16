package com.fresh.controller;

import com.fresh.dto.req.LoginReq;
import com.fresh.dto.req.RegisterReq;
import com.fresh.dto.resp.LoginResp;
import com.fresh.common.result.R;
import com.fresh.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "认证模块")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @ApiOperation("用户登录")
    @PostMapping("/user/login")
    public R<LoginResp> userLogin(@Validated @RequestBody LoginReq req) {
        return R.ok(authService.userLogin(req));
    }

    @ApiOperation("商家登录")
    @PostMapping("/merchant/login")
    public R<LoginResp> merchantLogin(@Validated @RequestBody LoginReq req) {
        return R.ok(authService.merchantLogin(req));
    }

    @ApiOperation("管理员登录")
    @PostMapping("/admin/login")
    public R<LoginResp> adminLogin(@Validated @RequestBody LoginReq req) {
        return R.ok(authService.adminLogin(req));
    }

    @ApiOperation("用户注册")
    @PostMapping("/user/register")
    public R<Void> userRegister(@Validated @RequestBody RegisterReq req) {
        authService.userRegister(req);
        return R.ok();
    }

    @ApiOperation("商家注册")
    @PostMapping("/merchant/register")
    public R<Void> merchantRegister(@Validated @RequestBody RegisterReq req) {
        authService.merchantRegister(req);
        return R.ok();
    }
}

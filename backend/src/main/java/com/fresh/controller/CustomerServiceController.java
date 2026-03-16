package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.entity.CsMessage;
import com.fresh.service.impl.CustomerServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "客服模块")
@RestController
@RequestMapping("/api")
public class CustomerServiceController {

    private final CustomerServiceImpl customerService;

    public CustomerServiceController(CustomerServiceImpl customerService) {
        this.customerService = customerService;
    }

    @ApiOperation("用户创建/获取客服会话")
    @PostMapping("/user/cs/session")
    public R<Long> createSession(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 健壮性处理：兼容前端传入 merchantId 的情况，默认 targetType 为 1 (商家)
        int targetType = 1;
        if (body.get("targetType") != null) {
            targetType = Integer.parseInt(body.get("targetType").toString());
        }
        
        Long targetId;
        if (body.get("targetId") != null) {
            targetId = Long.valueOf(body.get("targetId").toString());
        } else if (body.get("merchantId") != null) {
            targetId = Long.valueOf(body.get("merchantId").toString());
        } else {
            // 默认联系系统内置商户 1
            targetId = 1L;
        }
        
        return R.ok(customerService.createOrGetSession(userId, targetType, targetId));
    }

    @ApiOperation("用户会话列表")
    @GetMapping("/user/cs/sessions")
    public R<List<Map<String, Object>>> userSessions(HttpServletRequest request) {
        return R.ok(customerService.getUserSessions((Long) request.getAttribute("userId")));
    }

    @ApiOperation("获取会话消息列表")
    @GetMapping("/cs/sessions/{sessionId}/messages")
    public R<List<CsMessage>> messages(@PathVariable Long sessionId) {
        return R.ok(customerService.getMessages(sessionId));
    }

    @ApiOperation("发送消息（通用）")
    @PostMapping("/cs/sessions/{sessionId}/messages")
    public R<Void> sendMessage(@PathVariable Long sessionId, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long senderId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        int senderType = "USER".equals(role) ? 1 : "MERCHANT".equals(role) ? 2 : 3;
        String content = (String) body.get("content");
        customerService.sendMessage(sessionId, senderType, senderId, content);
        return R.ok();
    }

    @ApiOperation("商家会话列表")
    @GetMapping("/merchant/cs/sessions")
    public R<List<Map<String, Object>>> merchantSessions(HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        return R.ok(customerService.getTargetSessions(1, merchantId));
    }

    @ApiOperation("管理员会话列表")
    @GetMapping("/admin/cs/sessions")
    public R<List<Map<String, Object>>> adminSessions(HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("userId");
        return R.ok(customerService.getTargetSessions(2, adminId));
    }

    @ApiOperation("管理员转派会话给商家")
    @PutMapping("/admin/cs/sessions/{sessionId}/transfer")
    public R<Void> transfer(@PathVariable Long sessionId, @RequestParam Long merchantId) {
        customerService.transferToMerchant(sessionId, merchantId);
        return R.ok();
    }
}

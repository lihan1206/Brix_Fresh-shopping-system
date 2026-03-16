package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.entity.Outbound;
import com.fresh.entity.Warehouse;
import com.fresh.service.impl.WarehouseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Map;

@Api(tags = "仓库/出库模块")
@RestController
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    // ===== 商家 仓库 =====
    @ApiOperation("商家仓库列表")
    @GetMapping("/api/merchant/warehouse")
    public R<Map<String, Object>> merchantWarehouse(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        return R.ok(warehouseService.listWarehouse((Long) request.getAttribute("userId"), page, size));
    }

    @ApiOperation("商家新增/修改仓库记录")
    @PostMapping("/api/merchant/warehouse")
    public R<Void> saveWarehouse(@RequestBody Warehouse w, HttpServletRequest request) {
        w.setMerchantId((Long) request.getAttribute("userId"));
        warehouseService.saveWarehouse(w);
        return R.ok();
    }

    @ApiOperation("商家删除仓库记录")
    @DeleteMapping("/api/merchant/warehouse/{id}")
    public R<Void> deleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return R.ok();
    }

    @ApiOperation("商家出库操作")
    @PostMapping("/api/merchant/warehouse/{id}/outbound")
    public R<Void> outbound(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long merchantId = (Long) request.getAttribute("userId");
        int quantity = Integer.parseInt(body.get("quantity").toString());
        String reason = (String) body.getOrDefault("reason", "正常出库");
        LocalDate outDate = body.get("outDate") != null ? LocalDate.parse(body.get("outDate").toString()) : LocalDate.now();
        warehouseService.outbound(merchantId, id, quantity, reason, outDate);
        return R.ok();
    }

    // ===== 商家 出库记录 =====
    @ApiOperation("商家出库记录列表")
    @GetMapping("/api/merchant/outbound")
    public R<Map<String, Object>> merchantOutbound(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        return R.ok(warehouseService.listOutbound((Long) request.getAttribute("userId"), page, size));
    }

    @ApiOperation("商家修改出库记录")
    @PutMapping("/api/merchant/outbound/{id}")
    public R<Void> updateOutbound(@PathVariable Long id, @RequestBody Outbound outbound) {
        outbound.setId(id);
        warehouseService.updateOutbound(id, outbound);
        return R.ok();
    }

    @ApiOperation("商家删除出库记录")
    @DeleteMapping("/api/merchant/outbound/{id}")
    public R<Void> deleteOutbound(@PathVariable Long id) {
        warehouseService.deleteOutbound(id);
        return R.ok();
    }

    // ===== 管理员 仓库/出库 =====
    @ApiOperation("管理员查看所有仓库")
    @GetMapping("/api/admin/warehouse")
    public R<Map<String, Object>> adminWarehouse(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(warehouseService.listWarehouse(null, page, size));
    }

    @ApiOperation("管理员删除仓库记录")
    @DeleteMapping("/api/admin/warehouse/{id}")
    public R<Void> adminDeleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return R.ok();
    }

    @ApiOperation("管理员查看所有出库记录")
    @GetMapping("/api/admin/outbound")
    public R<Map<String, Object>> adminOutbound(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(warehouseService.listOutbound(null, page, size));
    }

    @ApiOperation("管理员删除出库记录")
    @DeleteMapping("/api/admin/outbound/{id}")
    public R<Void> adminDeleteOutbound(@PathVariable Long id) {
        warehouseService.deleteOutbound(id);
        return R.ok();
    }
}

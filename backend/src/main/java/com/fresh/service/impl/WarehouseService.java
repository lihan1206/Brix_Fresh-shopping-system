package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fresh.common.exception.BusinessException;
import com.fresh.entity.Warehouse;
import com.fresh.entity.Outbound;
import com.fresh.mapper.WarehouseMapper;
import com.fresh.mapper.OutboundMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class WarehouseService {

    private static final Logger log = LoggerFactory.getLogger(WarehouseService.class);

    private final WarehouseMapper warehouseMapper;
    private final OutboundMapper outboundMapper;

    public WarehouseService(WarehouseMapper warehouseMapper, OutboundMapper outboundMapper) {
        this.warehouseMapper = warehouseMapper;
        this.outboundMapper = outboundMapper;
    }

    public Map<String, Object> listWarehouse(Long merchantId, int page, int size) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<Warehouse>();
        if (merchantId != null) wrapper.eq(Warehouse::getMerchantId, merchantId);
        wrapper.orderByDesc(Warehouse::getCreatedAt);
        Page<Warehouse> p = warehouseMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", p.getRecords());
        map.put("total", p.getTotal());
        return map;
    }

    @Transactional
    public void saveWarehouse(Warehouse w) {
        if (w.getId() == null) warehouseMapper.insert(w);
        else warehouseMapper.updateById(w);
        log.info("仓库记录保存: merchantId={}, product={}", w.getMerchantId(), w.getProductName());
    }

    @Transactional
    public void deleteWarehouse(Long id) {
        warehouseMapper.deleteById(id);
    }

    @Transactional
    public void outbound(Long merchantId, Long warehouseId, int quantity, String reason, java.time.LocalDate outDate) {
        Warehouse w = warehouseMapper.selectById(warehouseId);
        if (w == null || !w.getMerchantId().equals(merchantId)) {
            throw new BusinessException("仓库记录不存在或无权限操作");
        }
        if (w.getQuantity() < quantity) {
            throw new BusinessException("出库数量不能超过库存数量");
        }
        w.setQuantity(w.getQuantity() - quantity);
        warehouseMapper.updateById(w);

        Outbound ob = new Outbound();
        ob.setMerchantId(merchantId);
        ob.setWarehouseId(warehouseId);
        ob.setProductName(w.getProductName());
        ob.setQuantity(quantity);
        ob.setReason(reason);
        ob.setOutDate(outDate);
        outboundMapper.insert(ob);
        log.info("出库操作: merchantId={}, warehouseId={}, qty={}", merchantId, warehouseId, quantity);
    }

    public Map<String, Object> listOutbound(Long merchantId, int page, int size) {
        LambdaQueryWrapper<Outbound> wrapper = new LambdaQueryWrapper<Outbound>();
        if (merchantId != null) wrapper.eq(Outbound::getMerchantId, merchantId);
        wrapper.orderByDesc(Outbound::getCreatedAt);
        Page<Outbound> p = outboundMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", p.getRecords());
        map.put("total", p.getTotal());
        return map;
    }

    @Transactional
    public void updateOutbound(Long id, Outbound update) {
        outboundMapper.updateById(update);
    }

    @Transactional
    public void deleteOutbound(Long id) {
        outboundMapper.deleteById(id);
    }
}

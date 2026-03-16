package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.entity.CsMessage;
import com.fresh.entity.CsSession;
import com.fresh.mapper.CsMessageMapper;
import com.fresh.mapper.CsSessionMapper;
import com.fresh.mapper.MerchantMapper;
import com.fresh.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CsSessionMapper csSessionMapper;
    private final CsMessageMapper csMessageMapper;
    private final MerchantMapper merchantMapper;

    public CustomerServiceImpl(CsSessionMapper csSessionMapper, CsMessageMapper csMessageMapper, MerchantMapper merchantMapper) {
        this.csSessionMapper = csSessionMapper;
        this.csMessageMapper = csMessageMapper;
        this.merchantMapper = merchantMapper;
    }

    @Transactional
    public Long createOrGetSession(Long userId, int targetType, Long targetId) {
        // 查找现有进行中的会话
        CsSession existing = csSessionMapper.selectOne(new LambdaQueryWrapper<CsSession>()
                .eq(CsSession::getUserId, userId)
                .eq(CsSession::getTargetType, targetType)
                .eq(CsSession::getTargetId, targetId)
                .eq(CsSession::getStatus, 1));
        if (existing != null) return existing.getId();
        CsSession session = new CsSession();
        session.setUserId(userId);
        session.setTargetType(targetType);
        session.setTargetId(targetId);
        session.setStatus(1);
        csSessionMapper.insert(session);
        return session.getId();
    }

    public List<Map<String, Object>> getUserSessions(Long userId) {
        List<CsSession> sessions = csSessionMapper.selectList(new LambdaQueryWrapper<CsSession>()
                .eq(CsSession::getUserId, userId).orderByDesc(CsSession::getUpdatedAt));
        return sessions.stream().map(s -> {
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", s.getId());
            vo.put("targetType", s.getTargetType());
            vo.put("targetId", s.getTargetId());
            vo.put("status", s.getStatus());
            if (s.getTargetType() == 1) {
                com.fresh.entity.Merchant m = merchantMapper.selectById(s.getTargetId());
                vo.put("targetName", m != null ? m.getShopName() : "已注销商家");
            } else {
                vo.put("targetName", "平台客服");
            }
            // 最新消息
            CsMessage lastMsg = csMessageMapper.selectOne(new LambdaQueryWrapper<CsMessage>()
                    .eq(CsMessage::getSessionId, s.getId()).orderByDesc(CsMessage::getCreatedAt).last("LIMIT 1"));
            if (lastMsg != null) {
                vo.put("lastMessage", lastMsg.getContent());
                vo.put("lastTime", lastMsg.getCreatedAt());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    public List<CsMessage> getMessages(Long sessionId) {
        return csMessageMapper.selectList(new LambdaQueryWrapper<CsMessage>()
                .eq(CsMessage::getSessionId, sessionId).orderByAsc(CsMessage::getCreatedAt));
    }

    @Transactional
    public void sendMessage(Long sessionId, int senderType, Long senderId, String content) {
        CsSession session = csSessionMapper.selectById(sessionId);
        if (session == null) throw new BusinessException("会话不存在");
        CsMessage msg = new CsMessage();
        msg.setSessionId(sessionId);
        msg.setSenderType(senderType);
        msg.setSenderId(senderId);
        msg.setContent(content);
        csMessageMapper.insert(msg);
        // 更新会话时间
        csSessionMapper.updateById(session);
    }

    // 获取商家/管理员的会话列表
    public List<Map<String, Object>> getTargetSessions(int targetType, Long targetId) {
        List<CsSession> sessions = csSessionMapper.selectList(new LambdaQueryWrapper<CsSession>()
                .eq(CsSession::getTargetType, targetType)
                .eq(CsSession::getTargetId, targetId)
                .orderByDesc(CsSession::getUpdatedAt));
        return sessions.stream().map(s -> {
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", s.getId());
            vo.put("userId", s.getUserId());
            vo.put("status", s.getStatus());
            CsMessage lastMsg = csMessageMapper.selectOne(new LambdaQueryWrapper<CsMessage>()
                    .eq(CsMessage::getSessionId, s.getId()).orderByDesc(CsMessage::getCreatedAt).last("LIMIT 1"));
            if (lastMsg != null) {
                vo.put("lastMessage", lastMsg.getContent());
                vo.put("lastTime", lastMsg.getCreatedAt());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void transferToMerchant(Long sessionId, Long merchantId) {
        CsSession session = csSessionMapper.selectById(sessionId);
        if (session == null) throw new BusinessException("会话不存在");
        
        session.setTargetType(1); // 1: 商家
        session.setTargetId(merchantId);
        csSessionMapper.updateById(session);

        // 发送系统提醒
        CsMessage msg = new CsMessage();
        msg.setSessionId(sessionId);
        msg.setSenderType(3); // 3: 管理员/系统
        msg.setSenderId(0L);
        msg.setContent("--- 平台客服已将此会话转派给商家处理 ---");
        csMessageMapper.insert(msg);
        log.info("会话 {} 已转派给商家 {}", sessionId, merchantId);
    }
}

package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.common.exception.BusinessException;
import com.fresh.dto.req.LoginReq;
import com.fresh.dto.req.RegisterReq;
import com.fresh.dto.resp.LoginResp;
import com.fresh.entity.Admin;
import com.fresh.entity.Merchant;
import com.fresh.entity.User;
import com.fresh.mapper.AdminMapper;
import com.fresh.mapper.MerchantMapper;
import com.fresh.mapper.UserMapper;
import com.fresh.service.AuthService;
import com.fresh.utils.JwtUtils;
import com.fresh.utils.Md5Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final AdminMapper adminMapper;
    private final JwtUtils jwtUtils;
    private final Md5Utils md5Utils;

    public AuthServiceImpl(UserMapper userMapper, MerchantMapper merchantMapper, AdminMapper adminMapper, JwtUtils jwtUtils, Md5Utils md5Utils) {
        this.userMapper = userMapper;
        this.merchantMapper = merchantMapper;
        this.adminMapper = adminMapper;
        this.jwtUtils = jwtUtils;
        this.md5Utils = md5Utils;
    }

    private static final int MAX_FAIL_COUNT = 5;

    @Override
    public LoginResp userLogin(LoginReq req) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername()));
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        if (user.getStatus() == 2) {
            throw new BusinessException(403, "账号正在审核中，请耐心等待");
        }
        // 检查当日失败次数
        checkLoginFail(user.getLoginFailCount(), user.getLastFailDate());
        if (!md5Utils.matches(req.getPassword(), user.getSalt(), user.getPassword())) {
            incrementUserFail(user);
            throw new BusinessException(401, "用户名或密码错误");
        }
        // 重置失败计数
        resetUserFail(user);
        log.info("用户登录成功: {}", user.getUsername());
        return buildLoginResp(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar(), "USER", null);
    }

    @Override
    public LoginResp merchantLogin(LoginReq req) {
        Merchant m = merchantMapper.selectOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUsername, req.getUsername()));
        if (m == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (m.getStatus() == 0) {
            throw new BusinessException(403, "账号已被冻结，请联系管理员");
        }
        if (m.getStatus() == 2) {
            throw new BusinessException(403, "账号正在审核中，请耐心等待");
        }
        checkLoginFail(m.getLoginFailCount(), m.getLastFailDate());
        if (!md5Utils.matches(req.getPassword(), m.getSalt(), m.getPassword())) {
            incrementMerchantFail(m);
            throw new BusinessException(401, "用户名或密码错误");
        }
        resetMerchantFail(m);
        log.info("商家登录成功: {}", m.getUsername());
        return buildLoginResp(m.getId(), m.getUsername(), m.getShopName(), m.getAvatar(), "MERCHANT", m.getShopName());
    }

    @Override
    public LoginResp adminLogin(LoginReq req) {
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, req.getUsername()));
        if (admin == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!md5Utils.matches(req.getPassword(), admin.getSalt(), admin.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        log.info("管理员登录成功: {}", admin.getUsername());
        return buildLoginResp(admin.getId(), admin.getUsername(), admin.getNickname(), admin.getAvatar(), "ADMIN", null);
    }

    @Override
    public void userRegister(RegisterReq req) {
        // 检查用户名重复
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已被注册");
        }
        String salt = md5Utils.generateSalt();
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(md5Utils.encode(req.getPassword(), salt));
        user.setSalt(salt);
        user.setNickname(req.getNickname() != null ? req.getNickname() : req.getUsername());
        user.setPhone(req.getPhone());
        user.setEmail(req.getEmail());
        user.setStatus(2);
        user.setLoginFailCount(0);
        userMapper.insert(user);
        log.info("新用户注册: {}", req.getUsername());
    }

    @Override
    public void merchantRegister(RegisterReq req) {
        Long count = merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUsername, req.getUsername()));
        if (count > 0) {
            throw new BusinessException("商家用户名已存在");
        }
        if (req.getShopName() == null || req.getShopName().isEmpty()) {
            throw new BusinessException("店铺名称不能为空");
        }
        String salt = md5Utils.generateSalt();
        Merchant m = new Merchant();
        m.setUsername(req.getUsername());
        m.setPassword(md5Utils.encode(req.getPassword(), salt));
        m.setSalt(salt);
        m.setShopName(req.getShopName());
        m.setShopDesc(req.getShopDesc());
        m.setPhone(req.getPhone());
        m.setEmail(req.getEmail());
        m.setLicense(req.getLicense());
        m.setStatus(2); // 2: 审核中
        m.setLoginFailCount(0);
        merchantMapper.insert(m);
        log.info("新商家注册: {}", req.getUsername());
    }

    // ---------- 工具方法 ----------
    private void checkLoginFail(int failCount, LocalDate lastFailDate) {
        if (failCount >= MAX_FAIL_COUNT && LocalDate.now().equals(lastFailDate)) {
            throw new BusinessException(429, "今日登录失败次数过多，请明天再试");
        }
    }

    private void incrementUserFail(User user) {
        if (!LocalDate.now().equals(user.getLastFailDate())) {
            user.setLoginFailCount(1);
        } else {
            user.setLoginFailCount(user.getLoginFailCount() + 1);
        }
        user.setLastFailDate(LocalDate.now());
        userMapper.updateById(user);
    }

    private void resetUserFail(User user) {
        user.setLoginFailCount(0);
        userMapper.updateById(user);
    }

    private void incrementMerchantFail(Merchant m) {
        if (!LocalDate.now().equals(m.getLastFailDate())) {
            m.setLoginFailCount(1);
        } else {
            m.setLoginFailCount(m.getLoginFailCount() + 1);
        }
        m.setLastFailDate(LocalDate.now());
        merchantMapper.updateById(m);
    }

    private void resetMerchantFail(Merchant m) {
        m.setLoginFailCount(0);
        merchantMapper.updateById(m);
    }

    private LoginResp buildLoginResp(Long id, String username, String nickname, String avatar, String role, String shopName) {
        String token = jwtUtils.generateToken(id, username, role);
        LoginResp resp = new LoginResp();
        resp.setToken(token);
        resp.setId(id);
        resp.setUsername(username);
        resp.setNickname(nickname);
        resp.setAvatar(avatar);
        resp.setRole(role);
        resp.setShopName(shopName);
        return resp;
    }
}

package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fresh.common.exception.BusinessException;
import com.fresh.entity.User;
import com.fresh.entity.Admin;
import com.fresh.entity.Merchant;
import com.fresh.entity.Address;
import com.fresh.mapper.*;
import com.fresh.utils.Md5Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final AdminMapper adminMapper;
    private final AddressMapper addressMapper;
    private final Md5Utils md5Utils;

    public UserService(UserMapper userMapper, MerchantMapper merchantMapper, AdminMapper adminMapper, AddressMapper addressMapper, Md5Utils md5Utils) {
        this.userMapper = userMapper;
        this.merchantMapper = merchantMapper;
        this.adminMapper = adminMapper;
        this.addressMapper = addressMapper;
        this.md5Utils = md5Utils;
    }

    public Map<String, Object> getUserProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", user.getId());
        vo.put("username", user.getUsername());
        vo.put("nickname", user.getNickname());
        vo.put("phone", user.getPhone());
        vo.put("email", user.getEmail());
        vo.put("avatar", user.getAvatar());
        return vo;
    }

    @Transactional
    public void updateUserProfile(Long userId, Map<String, Object> data) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (data.get("nickname") != null) user.setNickname((String) data.get("nickname"));
        if (data.get("phone") != null) user.setPhone((String) data.get("phone"));
        if (data.get("email") != null) user.setEmail((String) data.get("email"));
        if (data.get("avatar") != null) user.setAvatar((String) data.get("avatar"));
        userMapper.updateById(user);
    }

    @Transactional
    public void changePassword(Long userId, String oldPwd, String newPwd) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        if (!md5Utils.matches(oldPwd, user.getSalt(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        String newSalt = md5Utils.generateSalt();
        user.setSalt(newSalt);
        user.setPassword(md5Utils.encode(newPwd, newSalt));
        userMapper.updateById(user);
        log.info("用户[{}]修改密码成功", userId);
    }

    // ===== 地址 =====
    public List<Address> getAddresses(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId));
    }

    @Transactional
    public Long addAddress(Long userId, Address address) {
        address.setUserId(userId);
        if (address.getIsDefault() == 1) {
            // 清除其他默认
            addressMapper.selectList(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId))
                    .forEach(a -> { a.setIsDefault(0); addressMapper.updateById(a); });
        }
        addressMapper.insert(address);
        return address.getId();
    }

    @Transactional
    public void updateAddress(Long userId, Long addressId, Address address) {
        Address existing = addressMapper.selectById(addressId);
        if (existing == null || !existing.getUserId().equals(userId)) throw new BusinessException("地址不存在");
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.selectList(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId))
                    .forEach(a -> { a.setIsDefault(0); addressMapper.updateById(a); });
        }
        address.setId(addressId);
        address.setUserId(userId);
        addressMapper.updateById(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address existing = addressMapper.selectById(addressId);
        if (existing == null || !existing.getUserId().equals(userId)) throw new BusinessException("地址不存在");
        addressMapper.deleteById(addressId);
    }

    // ===== 管理员 - 用户管理 =====
    public Map<String, Object> adminListUsers(int page, int size, String keyword, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>();
        if (keyword != null && !keyword.isEmpty()) wrapper.like(User::getUsername, keyword).or().like(User::getNickname, keyword);
        if (status != null) wrapper.eq(User::getStatus, status);
        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);
        pageResult.getRecords().forEach(u -> u.setPassword(null));
        Map<String, Object> map = new HashMap<>();
        map.put("records", pageResult.getRecords());
        map.put("total", pageResult.getTotal());
        return map;
    }

    @Transactional
    public void adminSetUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Transactional
    public void adminDeleteUser(Long userId) {
        userMapper.deleteById(userId);
    }

    // ===== 管理员 - 商家管理 =====
    public Map<String, Object> adminListMerchants(int page, int size, String keyword, Integer status) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>();
        if (keyword != null && !keyword.isEmpty()) wrapper.like(Merchant::getUsername, keyword).or().like(Merchant::getShopName, keyword);
        if (status != null) wrapper.eq(Merchant::getStatus, status);
        wrapper.orderByDesc(Merchant::getCreatedAt);
        Page<Merchant> pageResult = merchantMapper.selectPage(new Page<>(page, size), wrapper);
        pageResult.getRecords().forEach(m -> m.setPassword(null));
        Map<String, Object> map = new HashMap<>();
        map.put("records", pageResult.getRecords());
        map.put("total", pageResult.getTotal());
        return map;
    }

    @Transactional
    public void adminSetMerchantStatus(Long merchantId, Integer status) {
        Merchant m = merchantMapper.selectById(merchantId);
        if (m == null) throw new BusinessException("商家不存在");
        m.setStatus(status);
        merchantMapper.updateById(m);
    }

    @Transactional
    public void adminDeleteMerchant(Long merchantId) {
        merchantMapper.deleteById(merchantId);
    }

    // ===== 商家 - 修改个人资料 =====
    public Map<String, Object> getMerchantProfile(Long merchantId) {
        Merchant m = merchantMapper.selectById(merchantId);
        if (m == null) throw new BusinessException("商家不存在");
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", m.getId()); vo.put("username", m.getUsername());
        vo.put("shopName", m.getShopName()); vo.put("shopDesc", m.getShopDesc());
        vo.put("phone", m.getPhone()); vo.put("email", m.getEmail()); 
        vo.put("avatar", m.getAvatar()); vo.put("license", m.getLicense());
        return vo;
    }

    @Transactional
    public void updateMerchantProfile(Long merchantId, Map<String, Object> data) {
        Merchant m = merchantMapper.selectById(merchantId);
        if (m == null) throw new BusinessException("商家不存在");
        if (data.get("shopName") != null) m.setShopName((String) data.get("shopName"));
        if (data.get("shopDesc") != null) m.setShopDesc((String) data.get("shopDesc"));
        if (data.get("phone") != null) m.setPhone((String) data.get("phone"));
        if (data.get("email") != null) m.setEmail((String) data.get("email"));
        if (data.get("avatar") != null) m.setAvatar((String) data.get("avatar"));
        merchantMapper.updateById(m);
    }

    @Transactional
    public void changeMerchantPassword(Long merchantId, String oldPwd, String newPwd) {
        Merchant m = merchantMapper.selectById(merchantId);
        if (m == null) throw new BusinessException("商家不存在");
        if (!md5Utils.matches(oldPwd, m.getSalt(), m.getPassword())) throw new BusinessException("原密码错误");
        String salt = md5Utils.generateSalt();
        m.setSalt(salt); m.setPassword(md5Utils.encode(newPwd, salt));
        merchantMapper.updateById(m);
    }

    // ===== 管理员 - 个人资料 =====
    public Map<String, Object> getAdminProfile(Long adminId) {
        Admin a = adminMapper.selectById(adminId);
        if (a == null) throw new BusinessException("管理员不存在");
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", a.getId()); vo.put("username", a.getUsername());
        vo.put("nickname", a.getNickname()); vo.put("phone", a.getPhone()); vo.put("email", a.getEmail());
        return vo;
    }

    @Transactional
    public void changeAdminPassword(Long adminId, String oldPwd, String newPwd) {
        Admin a = adminMapper.selectById(adminId);
        if (a == null) throw new BusinessException("管理员不存在");
        if (!md5Utils.matches(oldPwd, a.getSalt(), a.getPassword())) throw new BusinessException("原密码错误");
        String salt = md5Utils.generateSalt();
        a.setSalt(salt); a.setPassword(md5Utils.encode(newPwd, salt));
        adminMapper.updateById(a);
    }
}

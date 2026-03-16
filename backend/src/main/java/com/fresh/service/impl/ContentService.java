package com.fresh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fresh.common.exception.BusinessException;
import com.fresh.entity.Announcement;
import com.fresh.entity.Banner;
import com.fresh.entity.Advertisement;
import com.fresh.entity.Category;
import com.fresh.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContentService {

    private static final Logger log = LoggerFactory.getLogger(ContentService.class);

    private final AnnouncementMapper announcementMapper;
    private final BannerMapper bannerMapper;
    private final AdvertisementMapper advertisementMapper;
    private final CategoryMapper categoryMapper;

    public ContentService(AnnouncementMapper announcementMapper, BannerMapper bannerMapper, AdvertisementMapper advertisementMapper, CategoryMapper categoryMapper) {
        this.announcementMapper = announcementMapper;
        this.bannerMapper = bannerMapper;
        this.advertisementMapper = advertisementMapper;
        this.categoryMapper = categoryMapper;
    }

    // ===== 公告 =====
    public Map<String, Object> listAnnouncements(int page, int size) {
        Page<Announcement> p = announcementMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Announcement>().eq(Announcement::getStatus, 1).orderByDesc(Announcement::getCreatedAt));
        Map<String, Object> map = new HashMap<>();
        map.put("records", p.getRecords());
        map.put("total", p.getTotal());
        return map;
    }

    public List<Announcement> adminListAnnouncements(int page, int size) {
        return announcementMapper.selectList(new LambdaQueryWrapper<Announcement>().orderByDesc(Announcement::getCreatedAt));
    }

    @Transactional
    public void saveAnnouncement(Announcement a) {
        if (a.getId() == null) announcementMapper.insert(a);
        else announcementMapper.updateById(a);
    }

    @Transactional
    public void deleteAnnouncement(Long id) { announcementMapper.deleteById(id); }

    // ===== 轮播图 =====
    public List<Banner> listBanners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>().eq(Banner::getStatus, 1).orderByAsc(Banner::getSort));
    }

    public List<Banner> adminListBanners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort));
    }

    @Transactional
    public void saveBanner(Banner b) {
        if (b.getId() == null) bannerMapper.insert(b);
        else bannerMapper.updateById(b);
    }

    @Transactional
    public void deleteBanner(Long id) { bannerMapper.deleteById(id); }

    // ===== 广告 =====
    public List<Map<String, Object>> listAds(Integer type, Long merchantId) {
        LambdaQueryWrapper<Advertisement> wrapper = new LambdaQueryWrapper<Advertisement>()
                .eq(Advertisement::getStatus, 1);
        if (type != null) wrapper.eq(Advertisement::getType, type);
        if (merchantId != null) wrapper.eq(Advertisement::getMerchantId, merchantId);
        wrapper.orderByDesc(Advertisement::getCreatedAt);
        return advertisementMapper.selectList(wrapper).stream()
                .map(a -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", a.getId());
                    m.put("title", a.getTitle());
                    m.put("image", Optional.ofNullable(a.getImage()).orElse(""));
                    m.put("content", Optional.ofNullable(a.getContent()).orElse(""));
                    m.put("type", a.getType());
                    m.put("status", a.getStatus());
                    return m;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> merchantListAds(Long merchantId, int page, int size) {
        Page<Advertisement> p = advertisementMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Advertisement>().eq(Advertisement::getMerchantId, merchantId).orderByDesc(Advertisement::getCreatedAt));
        Map<String, Object> map = new HashMap<>();
        map.put("records", p.getRecords());
        map.put("total", p.getTotal());
        return map;
    }

    public Map<String, Object> adminListAds(int page, int size) {
        Page<Advertisement> p = advertisementMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Advertisement>().orderByDesc(Advertisement::getCreatedAt));
        Map<String, Object> map = new HashMap<>();
        map.put("records", p.getRecords());
        map.put("total", p.getTotal());
        return map;
    }

    @Transactional
    public void saveAd(Advertisement ad) {
        if (ad.getId() == null) advertisementMapper.insert(ad);
        else advertisementMapper.updateById(ad);
    }

    @Transactional
    public void deleteAd(Long id) { advertisementMapper.deleteById(id); }

    // ===== 商品分类 =====
    public List<Category> listCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
    }

    @Transactional
    public void saveCategory(Category c) {
        if (c.getId() == null) categoryMapper.insert(c);
        else categoryMapper.updateById(c);
    }

    @Transactional
    public void deleteCategory(Long id) { categoryMapper.deleteById(id); }
}

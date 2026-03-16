package com.fresh.controller;

import com.fresh.common.result.R;
import com.fresh.entity.Announcement;
import com.fresh.entity.Banner;
import com.fresh.entity.Advertisement;
import com.fresh.entity.Category;
import com.fresh.service.impl.ContentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "内容（公告/轮播图/广告/分类）模块")
@RestController
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    // ===== 公告 =====
    @ApiOperation("公告列表（公开）")
    @GetMapping("/api/public/announcements")
    public R<Map<String, Object>> announcements(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return R.ok(contentService.listAnnouncements(page, size));
    }

    @ApiOperation("管理员公告列表")
    @GetMapping("/api/admin/announcements")
    public R<List<Announcement>> adminAnnouncements() {
        return R.ok(contentService.adminListAnnouncements(1, 100));
    }

    @ApiOperation("管理员保存公告（新增/修改）")
    @PostMapping("/api/admin/announcements")
    public R<Void> saveAnnouncement(@RequestBody Announcement a) {
        contentService.saveAnnouncement(a);
        return R.ok();
    }

    @ApiOperation("管理员删除公告")
    @DeleteMapping("/api/admin/announcements/{id}")
    public R<Void> deleteAnnouncement(@PathVariable Long id) {
        contentService.deleteAnnouncement(id);
        return R.ok();
    }

    // ===== 轮播图 =====
    @ApiOperation("轮播图列表（公开）")
    @GetMapping("/api/public/banners")
    public R<List<Banner>> banners() {
        return R.ok(contentService.listBanners());
    }

    @ApiOperation("管理员轮播图列表")
    @GetMapping("/api/admin/banners")
    public R<List<Banner>> adminBanners() {
        return R.ok(contentService.adminListBanners());
    }

    @ApiOperation("管理员保存轮播图")
    @PostMapping("/api/admin/banners")
    public R<Void> saveBanner(@RequestBody Banner b) {
        contentService.saveBanner(b);
        return R.ok();
    }

    @ApiOperation("管理员删除轮播图")
    @DeleteMapping("/api/admin/banners/{id}")
    public R<Void> deleteBanner(@PathVariable Long id) {
        contentService.deleteBanner(id);
        return R.ok();
    }

    // ===== 广告 =====
    @ApiOperation("广告列表（公开）")
    @GetMapping("/api/public/ads")
    public R<List<Map<String, Object>>> ads(@RequestParam(required = false) Integer type, @RequestParam(required = false) Long merchantId) {
        return R.ok(contentService.listAds(type, merchantId));
    }

    @ApiOperation("商家广告列表")
    @GetMapping("/api/merchant/ads")
    public R<Map<String, Object>> merchantAds(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, HttpServletRequest request) {
        return R.ok(contentService.merchantListAds((Long) request.getAttribute("userId"), page, size));
    }

    @ApiOperation("商家保存广告")
    @PostMapping("/api/merchant/ads")
    public R<Void> saveMerchantAd(@RequestBody Advertisement ad, HttpServletRequest request) {
        ad.setMerchantId((Long) request.getAttribute("userId"));
        ad.setType(1);
        contentService.saveAd(ad);
        return R.ok();
    }

    @ApiOperation("商家删除广告")
    @DeleteMapping("/api/merchant/ads/{id}")
    public R<Void> deleteMerchantAd(@PathVariable Long id) {
        contentService.deleteAd(id);
        return R.ok();
    }

    @ApiOperation("管理员广告列表")
    @GetMapping("/api/admin/ads")
    public R<Map<String, Object>> adminAds(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return R.ok(contentService.adminListAds(page, size));
    }

    @ApiOperation("管理员保存广告")
    @PostMapping("/api/admin/ads")
    public R<Void> saveAdminAd(@RequestBody Advertisement ad) {
        ad.setType(2);
        contentService.saveAd(ad);
        return R.ok();
    }

    @ApiOperation("管理员删除广告")
    @DeleteMapping("/api/admin/ads/{id}")
    public R<Void> deleteAdminAd(@PathVariable Long id) {
        contentService.deleteAd(id);
        return R.ok();
    }

    // ===== 商品分类 =====
    @ApiOperation("商品分类列表（公开）")
    @GetMapping("/api/public/categories")
    public R<List<Category>> categories() {
        return R.ok(contentService.listCategories());
    }

    @ApiOperation("管理员保存分类")
    @PostMapping("/api/admin/categories")
    public R<Void> saveCategory(@RequestBody Category c) {
        contentService.saveCategory(c);
        return R.ok();
    }

    @ApiOperation("管理员删除分类")
    @DeleteMapping("/api/admin/categories/{id}")
    public R<Void> deleteCategory(@PathVariable Long id) {
        contentService.deleteCategory(id);
        return R.ok();
    }
}

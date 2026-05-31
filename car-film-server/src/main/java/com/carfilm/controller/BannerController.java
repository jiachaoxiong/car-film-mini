package com.carfilm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carfilm.common.Result;
import com.carfilm.entity.Banner;
import com.carfilm.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
public class BannerController {

    private final BannerMapper bannerMapper;

    @GetMapping
    public Result<?> list() {
        List<Banner> banners = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getStatus, 1)
                        .orderByAsc(Banner::getSortOrder));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Banner b : banners) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", b.getId());
            item.put("imageUrl", b.getImageUrl());
            item.put("linkType", b.getLinkType());
            item.put("linkId", b.getLinkId());
            item.put("title", b.getTitle());
            result.add(item);
        }
        return Result.ok(result);
    }
}

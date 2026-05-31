package com.carfilm.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carfilm.common.PageResult;
import com.carfilm.entity.*;
import com.carfilm.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CaseService {

    private final CaseMapper caseMapper;
    private final FilmMapper filmMapper;
    private final StoreMapper storeMapper;

    public PageResult<Map<String, Object>> getCaseList(Integer page, Integer pageSize,
                                                        Long filmId, String carBrand,
                                                        Integer isFeatured) {
        LambdaQueryWrapper<CaseEntity> wrapper = new LambdaQueryWrapper<CaseEntity>()
                .eq(CaseEntity::getStatus, 1);

        if (filmId != null) wrapper.eq(CaseEntity::getFilmId, filmId);
        if (StrUtil.isNotBlank(carBrand)) wrapper.eq(CaseEntity::getCarBrand, carBrand);
        if (isFeatured != null) wrapper.eq(CaseEntity::getIsFeatured, isFeatured);

        wrapper.orderByDesc(CaseEntity::getIsFeatured)
                .orderByDesc(CaseEntity::getId);

        Page<CaseEntity> casePage = new Page<>(page, pageSize);
        Page<CaseEntity> result = caseMapper.selectPage(casePage, wrapper);

        List<Map<String, Object>> list = new ArrayList<>();
        for (CaseEntity c : result.getRecords()) {
            list.add(buildCaseItem(c));
        }

        return new PageResult<>(list, result.getTotal(), page, pageSize);
    }

    public Map<String, Object> getCaseDetail(Long id) {
        CaseEntity c = caseMapper.selectById(id);
        if (c == null || c.getStatus() == 0) return null;

        Map<String, Object> detail = buildCaseItem(c);
        detail.put("beforeImages", c.getBeforeImages());
        detail.put("afterImages", c.getAfterImages());
        detail.put("description", c.getDescription());
        detail.put("durationDays", c.getDurationDays());
        detail.put("tags", c.getTags());

        // 浏览量+1
        c.setViewCount(c.getViewCount() + 1);
        caseMapper.updateById(c);

        return detail;
    }

    private Map<String, Object> buildCaseItem(CaseEntity c) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", c.getId());
        item.put("title", c.getTitle());
        item.put("carBrand", c.getCarBrand());
        item.put("carModel", c.getCarModel());
        item.put("coverImage", c.getCoverImage());
        item.put("cost", c.getCost());
        item.put("isFeatured", c.getIsFeatured());
        item.put("tags", c.getTags());
        item.put("viewCount", c.getViewCount());
        item.put("createdAt", c.getCreatedAt());

        // 关联改色膜
        if (c.getFilmId() != null) {
            Film film = filmMapper.selectById(c.getFilmId());
            if (film != null) {
                Map<String, Object> fMap = new HashMap<>();
                fMap.put("id", film.getId());
                fMap.put("name", film.getName());
                fMap.put("swatchUrl", film.getSwatchUrl());
                fMap.put("colorHex", film.getColorHex());
                item.put("film", fMap);
            }
        }

        // 关联门店
        if (c.getStoreId() != null) {
            Store store = storeMapper.selectById(c.getStoreId());
            if (store != null) {
                Map<String, Object> sMap = new HashMap<>();
                sMap.put("id", store.getId());
                sMap.put("name", store.getName());
                item.put("store", sMap);
            }
        }

        return item;
    }
}

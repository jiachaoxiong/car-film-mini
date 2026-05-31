package com.carfilm.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carfilm.common.PageResult;
import com.carfilm.dto.FilmQueryDTO;
import com.carfilm.entity.CaseEntity;
import com.carfilm.entity.Category;
import com.carfilm.entity.Film;
import com.carfilm.mapper.CaseMapper;
import com.carfilm.mapper.CategoryMapper;
import com.carfilm.mapper.FilmMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class FilmService {

    private final FilmMapper filmMapper;
    private final CategoryMapper categoryMapper;
    private final CaseMapper caseMapper;

    /**
     * 分页列表 (带筛选、搜索、排序)
     */
    public PageResult<Map<String, Object>> getFilmList(FilmQueryDTO query) {
        LambdaQueryWrapper<Film> wrapper = new LambdaQueryWrapper<Film>()
                .eq(Film::getStatus, 1);

        if (query.getCategoryId() != null) {
            wrapper.eq(Film::getCategoryId, query.getCategoryId());
        }
        if (StrUtil.isNotBlank(query.getTexture())) {
            wrapper.eq(Film::getTexture, query.getTexture());
        }
        if (StrUtil.isNotBlank(query.getBrand())) {
            wrapper.eq(Film::getBrand, query.getBrand());
        }
        if (query.getIsHot() != null) {
            wrapper.eq(Film::getIsHot, query.getIsHot());
        }
        if (query.getIsNew() != null) {
            wrapper.eq(Film::getIsNew, query.getIsNew());
        }
        if (StrUtil.isNotBlank(query.getKeyword())) {
            wrapper.and(w -> w.like(Film::getName, query.getKeyword())
                    .or().like(Film::getBrand, query.getKeyword())
                    .or().like(Film::getDescription, query.getKeyword()));
        }

        // 排序
        String sort = query.getSort();
        if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(Film::getPrice);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(Film::getPrice);
        } else {
            wrapper.orderByDesc(Film::getSortOrder).orderByDesc(Film::getId);
        }

        Page<Film> page = new Page<>(query.getPage(), query.getPageSize());
        Page<Film> filmPage = filmMapper.selectPage(page, wrapper);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Film film : filmPage.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", film.getId());
            item.put("name", film.getName());
            item.put("brand", film.getBrand());
            item.put("colorHex", film.getColorHex());
            item.put("swatchUrl", film.getSwatchUrl());
            item.put("imageUrl", film.getImageUrl());
            item.put("price", film.getPrice());
            item.put("unit", film.getUnit());
            item.put("texture", film.getTexture());
            item.put("isHot", film.getIsHot());
            item.put("isNew", film.getIsNew());

            // 关联分类名称
            if (film.getCategoryId() != null) {
                Category cat = categoryMapper.selectById(film.getCategoryId());
                if (cat != null) {
                    Map<String, Object> catInfo = new HashMap<>();
                    catInfo.put("id", cat.getId());
                    catInfo.put("name", cat.getName());
                    item.put("category", catInfo);
                }
            }
            list.add(item);
        }

        return new PageResult<>(list, filmPage.getTotal(), query.getPage(), query.getPageSize());
    }

    /**
     * 改色膜详情 (含关联案例)
     */
    public Map<String, Object> getFilmDetail(Long id) {
        Film film = filmMapper.selectById(id);
        if (film == null || film.getStatus() == 0) {
            return null;
        }

        Map<String, Object> detail = new HashMap<>();
        detail.put("id", film.getId());
        detail.put("name", film.getName());
        detail.put("brand", film.getBrand());
        detail.put("colorHex", film.getColorHex());
        detail.put("imageUrl", film.getImageUrl());
        detail.put("detailImages", film.getDetailImages());
        detail.put("swatchUrl", film.getSwatchUrl());
        detail.put("description", film.getDescription());
        detail.put("texture", film.getTexture());
        detail.put("price", film.getPrice());
        detail.put("stock", film.getStock());
        detail.put("unit", film.getUnit());
        detail.put("isHot", film.getIsHot());
        detail.put("isNew", film.getIsNew());

        // 关联分类
        if (film.getCategoryId() != null) {
            Category cat = categoryMapper.selectById(film.getCategoryId());
            if (cat != null) {
                Map<String, Object> catInfo = new HashMap<>();
                catInfo.put("id", cat.getId());
                catInfo.put("name", cat.getName());
                detail.put("category", catInfo);
            }
        }

        // 关联案例 (取前5个)
        List<CaseEntity> relatedCases = caseMapper.selectList(
                new LambdaQueryWrapper<CaseEntity>()
                        .eq(CaseEntity::getFilmId, id)
                        .eq(CaseEntity::getStatus, 1)
                        .orderByDesc(CaseEntity::getId)
                        .last("LIMIT 5"));
        List<Map<String, Object>> cases = new ArrayList<>();
        for (CaseEntity c : relatedCases) {
            Map<String, Object> cMap = new HashMap<>();
            cMap.put("id", c.getId());
            cMap.put("title", c.getTitle());
            cMap.put("coverImage", c.getCoverImage());
            cMap.put("carBrand", c.getCarBrand());
            cMap.put("carModel", c.getCarModel());
            cases.add(cMap);
        }
        detail.put("relatedCases", cases);

        // 推荐同分类其他产品 (取前6个)
        List<Film> relatedFilms = filmMapper.selectList(
                new LambdaQueryWrapper<Film>()
                        .eq(Film::getCategoryId, film.getCategoryId())
                        .ne(Film::getId, id)
                        .eq(Film::getStatus, 1)
                        .orderByDesc(Film::getIsHot)
                        .last("LIMIT 6"));
        List<Map<String, Object>> similar = new ArrayList<>();
        for (Film f : relatedFilms) {
            Map<String, Object> fMap = new HashMap<>();
            fMap.put("id", f.getId());
            fMap.put("name", f.getName());
            fMap.put("swatchUrl", f.getSwatchUrl());
            fMap.put("price", f.getPrice());
            fMap.put("colorHex", f.getColorHex());
            similar.add(fMap);
        }
        detail.put("relatedFilms", similar);

        return detail;
    }

    /**
     * 热门推荐
     */
    public List<Map<String, Object>> getHotFilms() {
        List<Film> films = filmMapper.selectList(
                new LambdaQueryWrapper<Film>()
                        .eq(Film::getStatus, 1)
                        .eq(Film::getIsHot, 1)
                        .orderByDesc(Film::getSortOrder)
                        .last("LIMIT 8"));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Film film : films) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", film.getId());
            item.put("name", film.getName());
            item.put("brand", film.getBrand());
            item.put("colorHex", film.getColorHex());
            item.put("swatchUrl", film.getSwatchUrl());
            item.put("imageUrl", film.getImageUrl());
            item.put("price", film.getPrice());
            item.put("texture", film.getTexture());
            result.add(item);
        }
        return result;
    }
}

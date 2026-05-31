package com.carfilm.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carfilm.common.PageResult;
import com.carfilm.entity.CaseEntity;
import com.carfilm.entity.Store;
import com.carfilm.mapper.CaseMapper;
import com.carfilm.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreMapper storeMapper;
    private final CaseMapper caseMapper;

    /**
     * 获取门店所在城市列表
     */
    public List<String> getCities() {
        List<Store> stores = storeMapper.selectList(
                new LambdaQueryWrapper<Store>()
                        .eq(Store::getStatus, 1)
                        .select(Store::getCity));
        return stores.stream()
                .map(Store::getCity)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());
    }

    public PageResult<Map<String, Object>> getStoreList(Integer page, Integer pageSize,
                                                         String city, BigDecimal lat, BigDecimal lng) {
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1);

        if (StrUtil.isNotBlank(city)) {
            wrapper.eq(Store::getCity, city);
        }

        wrapper.orderByAsc(Store::getSortOrder).orderByAsc(Store::getId);
        Page<Store> storePage = new Page<>(page, pageSize);
        Page<Store> result = storeMapper.selectPage(storePage, wrapper);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Store s : result.getRecords()) {
            Map<String, Object> item = buildStoreItem(s);
            // 计算距离
            if (lat != null && lng != null) {
                double distance = haversine(lat.doubleValue(), lng.doubleValue(),
                        s.getLatitude().doubleValue(), s.getLongitude().doubleValue());
                item.put("distance", Math.round(distance * 10) / 10.0);
            }
            list.add(item);
        }

        // 如果有经纬度，按距离排序
        if (lat != null && lng != null) {
            list.sort(Comparator.comparingDouble(m ->
                    ((Number) m.getOrDefault("distance", 9999.0)).doubleValue()));
        }

        return new PageResult<>(list, result.getTotal(), page, pageSize);
    }

    public Map<String, Object> getStoreDetail(Long id) {
        Store s = storeMapper.selectById(id);
        if (s == null || s.getStatus() == 0) return null;

        Map<String, Object> detail = buildStoreItem(s);
        detail.put("images", s.getImages());
        detail.put("description", s.getDescription());

        // 近期案例
        List<CaseEntity> recentCases = caseMapper.selectList(
                new LambdaQueryWrapper<CaseEntity>()
                        .eq(CaseEntity::getStoreId, id)
                        .eq(CaseEntity::getStatus, 1)
                        .orderByDesc(CaseEntity::getId)
                        .last("LIMIT 5"));
        List<Map<String, Object>> cases = new ArrayList<>();
        for (CaseEntity c : recentCases) {
            Map<String, Object> cMap = new HashMap<>();
            cMap.put("id", c.getId());
            cMap.put("title", c.getTitle());
            cMap.put("coverImage", c.getCoverImage());
            cMap.put("carBrand", c.getCarBrand());
            cMap.put("carModel", c.getCarModel());
            cases.add(cMap);
        }
        detail.put("recentCases", cases);

        return detail;
    }

    private Map<String, Object> buildStoreItem(Store s) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", s.getId());
        item.put("name", s.getName());
        item.put("address", s.getAddress());
        item.put("phone", s.getPhone());
        item.put("businessHours", s.getBusinessHours());
        item.put("latitude", s.getLatitude());
        item.put("longitude", s.getLongitude());
        item.put("coverImage", s.getCoverImage());
        item.put("city", s.getCity());
        item.put("district", s.getDistrict());
        return item;
    }

    /** Haversine 公式计算两点距离 (km) */
    private double haversine(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

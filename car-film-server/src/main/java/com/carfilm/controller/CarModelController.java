package com.carfilm.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carfilm.common.Result;
import com.carfilm.entity.CarModel;
import com.carfilm.mapper.CarModelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/car-models")
@RequiredArgsConstructor
public class CarModelController {

    private final CarModelMapper carModelMapper;

    @GetMapping
    public Result<?> list(String brand, String bodyType) {
        LambdaQueryWrapper<CarModel> wrapper = new LambdaQueryWrapper<CarModel>()
                .orderByAsc(CarModel::getSortOrder).orderByAsc(CarModel::getId);
        if (StrUtil.isNotBlank(brand)) wrapper.eq(CarModel::getBrand, brand);
        if (StrUtil.isNotBlank(bodyType)) wrapper.eq(CarModel::getBodyType, bodyType);

        List<CarModel> models = carModelMapper.selectList(wrapper);
        return Result.ok(models);
    }

    /** 获取所有品牌 (去重) */
    @GetMapping("/brands")
    public Result<?> brands() {
        List<CarModel> models = carModelMapper.selectList(null);
        Set<String> brands = new LinkedHashSet<>();
        for (CarModel m : models) {
            if (StrUtil.isNotBlank(m.getBrand())) brands.add(m.getBrand());
        }
        return Result.ok(new ArrayList<>(brands));
    }
}

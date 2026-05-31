package com.carfilm.controller;

import com.carfilm.common.BizException;
import com.carfilm.common.Result;
import com.carfilm.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @GetMapping("/cities")
    public Result<?> cities() {
        return Result.ok(storeService.getCities());
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          String city, BigDecimal lat, BigDecimal lng) {
        return Result.ok(storeService.getStoreList(page, pageSize, city, lat, lng));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Map<String, Object> detail = storeService.getStoreDetail(id);
        if (detail == null) {
            throw new BizException(1004, "门店不存在");
        }
        return Result.ok(detail);
    }
}

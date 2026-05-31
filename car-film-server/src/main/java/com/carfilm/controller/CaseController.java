package com.carfilm.controller;

import com.carfilm.common.BizException;
import com.carfilm.common.Result;
import com.carfilm.service.CaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
public class CaseController {

    private final CaseService caseService;

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          Long filmId, String carBrand, Integer isFeatured) {
        return Result.ok(caseService.getCaseList(page, pageSize, filmId, carBrand, isFeatured));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Map<String, Object> detail = caseService.getCaseDetail(id);
        if (detail == null) {
            throw new BizException(1004, "案例不存在");
        }
        return Result.ok(detail);
    }
}

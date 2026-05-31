package com.carfilm.controller;

import com.carfilm.common.Result;
import com.carfilm.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public Result<?> list() {
        return Result.ok(categoryService.getAllCategories());
    }
}

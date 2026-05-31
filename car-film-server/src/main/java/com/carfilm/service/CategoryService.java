package com.carfilm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carfilm.entity.Category;
import com.carfilm.entity.Film;
import com.carfilm.mapper.CategoryMapper;
import com.carfilm.mapper.FilmMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final FilmMapper filmMapper;

    public List<Map<String, Object>> getAllCategories() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Category cat : categories) {
            long count = filmMapper.selectCount(
                    new LambdaQueryWrapper<Film>()
                            .eq(Film::getCategoryId, cat.getId())
                            .eq(Film::getStatus, 1));
            Map<String, Object> item = new HashMap<>();
            item.put("id", cat.getId());
            item.put("name", cat.getName());
            item.put("icon", cat.getIcon());
            item.put("sortOrder", cat.getSortOrder());
            item.put("filmCount", count);
            result.add(item);
        }
        return result;
    }
}

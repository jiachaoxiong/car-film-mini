package com.carfilm.controller;

import com.carfilm.common.BizException;
import com.carfilm.common.Result;
import com.carfilm.dto.FilmQueryDTO;
import com.carfilm.service.FilmService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/films")
@RequiredArgsConstructor
public class FilmController {

    private final FilmService filmService;

    @GetMapping
    public Result<?> list(FilmQueryDTO query) {
        return Result.ok(filmService.getFilmList(query));
    }

    @GetMapping("/hot")
    public Result<?> hot() {
        return Result.ok(filmService.getHotFilms());
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Map<String, Object> detail = filmService.getFilmDetail(id);
        if (detail == null) {
            throw new BizException(1004, "改色膜不存在");
        }
        return Result.ok(detail);
    }
}

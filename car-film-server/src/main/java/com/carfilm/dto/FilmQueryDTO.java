package com.carfilm.dto;

import lombok.Data;

@Data
public class FilmQueryDTO {
    private Long categoryId;
    private String texture;     // matte/glossy/metallic/gradient/chrome/carbon
    private String brand;
    private String keyword;
    private Integer isHot;
    private Integer isNew;
    private String sort;        // price_asc/price_desc/newest
    private Integer page = 1;
    private Integer pageSize = 20;
}

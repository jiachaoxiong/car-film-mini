package com.carfilm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cases")
public class CaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String carBrand;
    private String carModel;
    private Long filmId;
    private Long storeId;
    private String beforeImages;
    private String afterImages;
    private String coverImage;
    private String description;
    private BigDecimal cost;
    private Integer durationDays;
    private String tags;
    private Integer isFeatured;
    private Integer viewCount;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

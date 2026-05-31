package com.carfilm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("films")
public class Film {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String name;
    private String brand;
    private String colorHex;
    private String imageUrl;
    private String detailImages;
    private String swatchUrl;
    private String description;
    private String texture;
    private BigDecimal price;
    private Integer stock;
    private String unit;
    private Integer isHot;
    private Integer isNew;
    private Integer status;
    private Integer sortOrder;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

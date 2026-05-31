package com.carfilm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("car_models")
public class CarModel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String brand;
    private String series;
    private String modelName;
    private String bodyType;
    private String outlineImage;
    private Integer sortOrder;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

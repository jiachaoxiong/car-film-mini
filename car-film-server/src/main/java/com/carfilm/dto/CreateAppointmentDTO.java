package com.carfilm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateAppointmentDTO {
    @NotNull(message = "门店不能为空")
    private Long storeId;
    private Long filmId;
    private String carBrand;
    private String carModel;
    private String carPlate;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    @NotNull(message = "预约日期不能为空")
    private LocalDate appointDate;

    private String appointTime;
    private String remark;
}

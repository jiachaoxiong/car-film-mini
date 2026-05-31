package com.carfilm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderDTO {
    private Long storeId;

    @NotEmpty(message = "订单明细不能为空")
    private List<OrderItemDTO> items;

    private String carBrand;
    private String carModel;
    private String carPlate;
    private String carYear;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    private String remark;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "改色膜ID不能为空")
        private Long filmId;
        private BigDecimal quantity = BigDecimal.ONE;
    }
}

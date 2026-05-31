package com.carfilm.controller;

import com.carfilm.common.BizException;
import com.carfilm.common.Result;
import com.carfilm.dto.CreateOrderDTO;
import com.carfilm.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<?> create(@Valid @RequestBody CreateOrderDTO dto) {
        return Result.ok(orderService.createOrder(dto));
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          String status) {
        return Result.ok(orderService.getMyOrders(page, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Map<String, Object> detail = orderService.getOrderDetail(id);
        if (detail == null) {
            throw new BizException(1004, "订单不存在");
        }
        return Result.ok(detail);
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.ok();
    }
}

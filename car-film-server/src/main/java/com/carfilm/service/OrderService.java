package com.carfilm.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carfilm.common.BizException;
import com.carfilm.common.PageResult;
import com.carfilm.dto.CreateOrderDTO;
import com.carfilm.entity.*;
import com.carfilm.mapper.*;
import com.carfilm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final FilmMapper filmMapper;
    private final StoreMapper storeMapper;

    @Transactional
    public Map<String, Object> createOrder(CreateOrderDTO dto) {
        Long userId = UserContext.getUserId();

        // 生成订单号
        String orderNo = DateUtil.format(DateUtil.date(), "yyyyMMddHHmmss")
                + RandomUtil.randomNumbers(6);

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
            Film film = filmMapper.selectById(itemDTO.getFilmId());
            if (film == null || film.getStatus() == 0) {
                throw new BizException("改色膜不存在或已下架");
            }
            if (film.getStock() < itemDTO.getQuantity().intValue()) {
                throw new BizException(film.getName() + " 库存不足");
            }

            OrderItem item = new OrderItem();
            item.setFilmId(film.getId());
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(film.getPrice());
            item.setSubtotal(film.getPrice().multiply(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(item.getSubtotal());
            items.add(item);
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setStoreId(dto.getStoreId());
        order.setCarBrand(dto.getCarBrand());
        order.setCarModel(dto.getCarModel());
        order.setCarPlate(dto.getCarPlate());
        order.setCarYear(dto.getCarYear());
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setTotalAmount(totalAmount);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setStatus("pending");
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        // 插入订单明细
        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", order.getId());
        result.put("orderNo", orderNo);
        result.put("totalAmount", totalAmount);
        result.put("status", "pending");
        return result;
    }

    public PageResult<Map<String, Object>> getMyOrders(Integer page, Integer pageSize, String status) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getId);

        Page<Order> orderPage = new Page<>(page, pageSize);
        Page<Order> result = orderMapper.selectPage(orderPage, wrapper);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Order order : result.getRecords()) {
            list.add(buildOrderItem(order));
        }

        return new PageResult<>(list, result.getTotal(), page, pageSize);
    }

    public Map<String, Object> getOrderDetail(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) return null;
        if (!order.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(1003, "无权查看此订单");
        }

        Map<String, Object> detail = buildOrderItem(order);

        // 订单明细
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        List<Map<String, Object>> itemList = new ArrayList<>();
        for (OrderItem item : items) {
            Map<String, Object> iMap = new HashMap<>();
            iMap.put("id", item.getId());
            iMap.put("filmId", item.getFilmId());
            iMap.put("quantity", item.getQuantity());
            iMap.put("unitPrice", item.getUnitPrice());
            iMap.put("subtotal", item.getSubtotal());

            Film film = filmMapper.selectById(item.getFilmId());
            if (film != null) {
                iMap.put("filmName", film.getName());
                iMap.put("filmImage", film.getSwatchUrl());
            }
            itemList.add(iMap);
        }
        detail.put("items", itemList);
        detail.put("remark", order.getRemark());

        return detail;
    }

    public void cancelOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new BizException("订单不存在");
        if (!order.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(1003, "无权操作此订单");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new BizException(3001, "只有待确认的订单可以取消");
        }
        order.setStatus("cancelled");
        orderMapper.updateById(order);
    }

    private Map<String, Object> buildOrderItem(Order order) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", order.getId());
        item.put("orderNo", order.getOrderNo());
        item.put("totalAmount", order.getTotalAmount());
        item.put("paidAmount", order.getPaidAmount());
        item.put("status", order.getStatus());
        item.put("carBrand", order.getCarBrand());
        item.put("carModel", order.getCarModel());
        item.put("carPlate", order.getCarPlate());
        item.put("contactName", order.getContactName());
        item.put("contactPhone", order.getContactPhone());
        item.put("createdAt", order.getCreatedAt());

        if (order.getStoreId() != null) {
            Store store = storeMapper.selectById(order.getStoreId());
            if (store != null) {
                Map<String, Object> sMap = new HashMap<>();
                sMap.put("id", store.getId());
                sMap.put("name", store.getName());
                item.put("store", sMap);
            }
        }
        return item;
    }
}

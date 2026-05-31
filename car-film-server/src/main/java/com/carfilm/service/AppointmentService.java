package com.carfilm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.carfilm.common.BizException;
import com.carfilm.common.PageResult;
import com.carfilm.dto.CreateAppointmentDTO;
import com.carfilm.entity.*;
import com.carfilm.mapper.*;
import com.carfilm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final StoreMapper storeMapper;
    private final FilmMapper filmMapper;

    public Map<String, Object> createAppointment(CreateAppointmentDTO dto) {
        Long userId = UserContext.getUserId();

        Appointment appt = new Appointment();
        appt.setUserId(userId);
        appt.setStoreId(dto.getStoreId());
        appt.setFilmId(dto.getFilmId());
        appt.setCarBrand(dto.getCarBrand());
        appt.setCarModel(dto.getCarModel());
        appt.setCarPlate(dto.getCarPlate());
        appt.setContactName(dto.getContactName());
        appt.setContactPhone(dto.getContactPhone());
        appt.setAppointDate(dto.getAppointDate());
        appt.setAppointTime(dto.getAppointTime());
        appt.setStatus("pending");
        appt.setRemark(dto.getRemark());
        appointmentMapper.insert(appt);

        Map<String, Object> result = new HashMap<>();
        result.put("id", appt.getId());
        result.put("status", "pending");
        return result;
    }

    public PageResult<Map<String, Object>> getMyAppointments(Integer page, Integer pageSize, String status) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getAppointDate).orderByDesc(Appointment::getId);

        Page<Appointment> apptPage = new Page<>(page, pageSize);
        Page<Appointment> result = appointmentMapper.selectPage(apptPage, wrapper);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Appointment appt : result.getRecords()) {
            list.add(buildAppointmentItem(appt));
        }

        return new PageResult<>(list, result.getTotal(), page, pageSize);
    }

    public void cancelAppointment(Long id) {
        Appointment appt = appointmentMapper.selectById(id);
        if (appt == null) throw new BizException("预约不存在");
        if (!appt.getUserId().equals(UserContext.getUserId())) {
            throw new BizException(1003, "无权操作此预约");
        }
        if (!"pending".equals(appt.getStatus())) {
            throw new BizException(3001, "只有待确认的预约可以取消");
        }
        appt.setStatus("cancelled");
        appointmentMapper.updateById(appt);
    }

    private Map<String, Object> buildAppointmentItem(Appointment appt) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", appt.getId());
        item.put("carBrand", appt.getCarBrand());
        item.put("carModel", appt.getCarModel());
        item.put("carPlate", appt.getCarPlate());
        item.put("contactName", appt.getContactName());
        item.put("contactPhone", appt.getContactPhone());
        item.put("appointDate", appt.getAppointDate());
        item.put("appointTime", appt.getAppointTime());
        item.put("status", appt.getStatus());
        item.put("remark", appt.getRemark());
        item.put("createdAt", appt.getCreatedAt());

        if (appt.getStoreId() != null) {
            Store store = storeMapper.selectById(appt.getStoreId());
            if (store != null) {
                Map<String, Object> sMap = new HashMap<>();
                sMap.put("id", store.getId());
                sMap.put("name", store.getName());
                sMap.put("address", store.getAddress());
                item.put("store", sMap);
            }
        }

        if (appt.getFilmId() != null) {
            Film film = filmMapper.selectById(appt.getFilmId());
            if (film != null) {
                Map<String, Object> fMap = new HashMap<>();
                fMap.put("id", film.getId());
                fMap.put("name", film.getName());
                fMap.put("swatchUrl", film.getSwatchUrl());
                item.put("film", fMap);
            }
        }

        return item;
    }
}

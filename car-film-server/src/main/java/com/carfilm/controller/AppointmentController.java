package com.carfilm.controller;

import com.carfilm.common.Result;
import com.carfilm.dto.CreateAppointmentDTO;
import com.carfilm.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public Result<?> create(@Valid @RequestBody CreateAppointmentDTO dto) {
        return Result.ok(appointmentService.createAppointment(dto));
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          String status) {
        return Result.ok(appointmentService.getMyAppointments(page, pageSize, status));
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return Result.ok();
    }
}

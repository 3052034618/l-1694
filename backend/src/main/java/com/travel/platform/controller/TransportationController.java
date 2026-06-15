package com.travel.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.common.Result;
import com.travel.platform.entity.Transportation;
import com.travel.platform.service.TransportationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transportations")
@RequiredArgsConstructor
public class TransportationController {

    private final TransportationService transportationService;

    @GetMapping
    public Result<IPage<Transportation>> list(
            @RequestParam(required = false) String departureCity,
            @RequestParam(required = false) String arrivalCity,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String date,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        IPage<Transportation> page = transportationService.list(departureCity, arrivalCity, type, date, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Transportation> getById(@PathVariable Long id) {
        Transportation transportation = transportationService.getById(id);
        return Result.success(transportation);
    }
}

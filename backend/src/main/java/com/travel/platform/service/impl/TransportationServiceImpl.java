package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.entity.Transportation;
import com.travel.platform.mapper.TransportationMapper;
import com.travel.platform.service.TransportationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransportationServiceImpl implements TransportationService {

    private final TransportationMapper transportationMapper;

    @Override
    public IPage<Transportation> list(String departureCity, String arrivalCity, String type, String date, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Transportation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Transportation::getStatus, 1);
        if (StrUtil.isNotBlank(departureCity)) {
            wrapper.eq(Transportation::getDepartureCity, departureCity);
        }
        if (StrUtil.isNotBlank(arrivalCity)) {
            wrapper.eq(Transportation::getArrivalCity, arrivalCity);
        }
        if (StrUtil.isNotBlank(type)) {
            wrapper.eq(Transportation::getType, type);
        }
        if (StrUtil.isNotBlank(date)) {
            LocalDate localDate = LocalDate.parse(date);
            LocalDateTime startOfDay = localDate.atStartOfDay();
            LocalDateTime endOfDay = localDate.atTime(23, 59, 59);
            wrapper.between(Transportation::getDepartureTime, startOfDay, endOfDay);
        }
        wrapper.orderByAsc(Transportation::getDepartureTime, Transportation::getPrice);
        Page<Transportation> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        return transportationMapper.selectPage(page, wrapper);
    }

    @Override
    public Transportation getById(Long id) {
        return transportationMapper.selectById(id);
    }
}

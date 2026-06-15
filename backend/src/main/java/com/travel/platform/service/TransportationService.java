package com.travel.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.entity.Transportation;

public interface TransportationService {

    IPage<Transportation> list(String departureCity, String arrivalCity, String type, String date, Integer pageNum, Integer pageSize);

    Transportation getById(Long id);
}

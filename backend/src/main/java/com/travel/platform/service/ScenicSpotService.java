package com.travel.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.entity.ScenicSpot;

public interface ScenicSpotService {

    IPage<ScenicSpot> list(String city, String category, String keyword, Integer pageNum, Integer pageSize);

    ScenicSpot getById(Long id);
}

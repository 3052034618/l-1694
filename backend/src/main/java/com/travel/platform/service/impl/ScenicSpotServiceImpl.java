package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.entity.ScenicSpot;
import com.travel.platform.mapper.ScenicSpotMapper;
import com.travel.platform.service.ScenicSpotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScenicSpotServiceImpl implements ScenicSpotService {

    private final ScenicSpotMapper scenicSpotMapper;

    @Override
    public IPage<ScenicSpot> list(String city, String category, String keyword, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ScenicSpot> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScenicSpot::getStatus, 1);
        if (StrUtil.isNotBlank(city)) {
            wrapper.eq(ScenicSpot::getCity, city);
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(ScenicSpot::getCategory, category);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(ScenicSpot::getName, keyword);
        }
        wrapper.orderByDesc(ScenicSpot::getPopularity, ScenicSpot::getRating);
        Page<ScenicSpot> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        return scenicSpotMapper.selectPage(page, wrapper);
    }

    @Override
    public ScenicSpot getById(Long id) {
        return scenicSpotMapper.selectById(id);
    }
}

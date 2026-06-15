package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.entity.GuideInfo;
import com.travel.platform.mapper.GuideInfoMapper;
import com.travel.platform.service.GuideService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuideServiceImpl implements GuideService {

    private final GuideInfoMapper guideInfoMapper;

    @Override
    public IPage<GuideInfo> list(Long agencyId, String specialty, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<GuideInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideInfo::getStatus, 1);
        if (agencyId != null) {
            wrapper.eq(GuideInfo::getAgencyId, agencyId);
        }
        if (StrUtil.isNotBlank(specialty)) {
            wrapper.like(GuideInfo::getSpecialty, specialty);
        }
        wrapper.orderByDesc(GuideInfo::getRating, GuideInfo::getExperience);
        Page<GuideInfo> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        return guideInfoMapper.selectPage(page, wrapper);
    }

    @Override
    public GuideInfo getById(Long id) {
        return guideInfoMapper.selectById(id);
    }

    @Override
    public List<GuideInfo> getTopGuides(Integer limit) {
        LambdaQueryWrapper<GuideInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideInfo::getStatus, 1)
                .orderByDesc(GuideInfo::getRating, GuideInfo::getTotalTours)
                .last("LIMIT " + (limit != null ? limit : 10));
        return guideInfoMapper.selectList(wrapper);
    }
}

package com.travel.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.entity.GuideInfo;

import java.util.List;

public interface GuideService {

    IPage<GuideInfo> list(Long agencyId, String specialty, Integer pageNum, Integer pageSize);

    GuideInfo getById(Long id);

    List<GuideInfo> getTopGuides(Integer limit);
}

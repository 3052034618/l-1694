package com.travel.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.common.Result;
import com.travel.platform.entity.GuideInfo;
import com.travel.platform.service.GuideService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/guides")
@RequiredArgsConstructor
public class GuideController {

    private final GuideService guideService;

    @GetMapping
    public Result<IPage<GuideInfo>> list(
            @RequestParam(required = false) Long agencyId,
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        IPage<GuideInfo> page = guideService.list(agencyId, specialty, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/top")
    public Result<List<GuideInfo>> getTopGuides(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<GuideInfo> guides = guideService.getTopGuides(limit);
        return Result.success(guides);
    }

    @GetMapping("/{id}")
    public Result<GuideInfo> getById(@PathVariable Long id) {
        GuideInfo guide = guideService.getById(id);
        return Result.success(guide);
    }
}

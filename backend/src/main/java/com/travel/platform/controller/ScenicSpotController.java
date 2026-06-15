package com.travel.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.common.Result;
import com.travel.platform.entity.ScenicSpot;
import com.travel.platform.service.ScenicSpotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scenic-spots")
@RequiredArgsConstructor
public class ScenicSpotController {

    private final ScenicSpotService scenicSpotService;

    @GetMapping
    public Result<IPage<ScenicSpot>> list(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        IPage<ScenicSpot> page = scenicSpotService.list(city, category, keyword, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<ScenicSpot> getById(@PathVariable Long id) {
        ScenicSpot scenicSpot = scenicSpotService.getById(id);
        return Result.success(scenicSpot);
    }
}

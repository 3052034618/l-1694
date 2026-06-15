package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.dto.ItineraryGenerateDTO;
import com.travel.platform.service.ItineraryService;
import com.travel.platform.vo.ItineraryPlanVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/itinerary")
@RequiredArgsConstructor
public class ItineraryController {

    private final ItineraryService itineraryService;

    @PostMapping("/plans/generate")
    public Result<List<ItineraryPlanVO>> generateItinerary(
            @Validated @RequestBody ItineraryGenerateDTO dto) {
        List<ItineraryPlanVO> plans = itineraryService.generateItinerary(dto);
        return Result.success("行程方案生成成功", plans);
    }

    @PostMapping("/plans/save")
    public Result<ItineraryPlanVO> savePlan(
            @Validated @RequestBody ItineraryGenerateDTO dto) {
        ItineraryPlanVO plan = itineraryService.savePlan(dto);
        return Result.success("方案保存成功", plan);
    }

    @GetMapping("/plans/{id}")
    public Result<ItineraryPlanVO> getPlanDetail(@PathVariable Long id) {
        ItineraryPlanVO plan = itineraryService.getPlanDetail(id);
        return Result.success(plan);
    }

    @GetMapping("/plans/my")
    public Result<List<ItineraryPlanVO>> getMyPlans() {
        List<ItineraryPlanVO> plans = itineraryService.getMyPlans();
        return Result.success(plans);
    }

    @PostMapping("/plans/{id}/confirm")
    public Result<Void> confirmPlan(@PathVariable Long id) {
        itineraryService.confirmPlan(id);
        return Result.success("方案确认成功", null);
    }
}

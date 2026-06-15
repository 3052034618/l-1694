package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.entity.MonthlyPerformance;
import com.travel.platform.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @GetMapping("/monthly-performance")
    public Result<MonthlyPerformance> getMonthlyPerformance(
            @RequestParam String month,
            @RequestParam(required = false) Long agencyId) {
        MonthlyPerformance performance = financeService.getMonthlyPerformance(month, agencyId);
        return Result.success(performance);
    }

    @GetMapping("/agency-ranking")
    public Result<List<MonthlyPerformance>> getAgencyRanking(@RequestParam String month) {
        List<MonthlyPerformance> ranking = financeService.getAgencyRanking(month);
        return Result.success(ranking);
    }

    @PostMapping("/generate-report")
    public Result<Void> generateMonthlyReport(@RequestParam String month) {
        financeService.generateMonthlyReport(month);
        return Result.success("报表生成成功", null);
    }

    @GetMapping("/agency-stats")
    public Result<List<MonthlyPerformance>> getMyAgencyFinance(
            @RequestParam(required = false) Integer year) {
        List<MonthlyPerformance> stats = financeService.getMyAgencyFinance(year);
        return Result.success(stats);
    }
}

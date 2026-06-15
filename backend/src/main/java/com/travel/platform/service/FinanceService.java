package com.travel.platform.service;

import com.travel.platform.entity.MonthlyPerformance;

import java.util.List;

public interface FinanceService {

    MonthlyPerformance getMonthlyPerformance(String month, Long agencyId);

    List<MonthlyPerformance> getAgencyRanking(String month);

    void generateMonthlyReport(String month);

    List<MonthlyPerformance> getMyAgencyFinance(Integer year);
}

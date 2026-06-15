package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.platform.entity.*;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.*;
import com.travel.platform.service.FinanceService;
import com.travel.platform.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final MonthlyPerformanceMapper monthlyPerformanceMapper;
    private final TravelOrderMapper travelOrderMapper;
    private final ComplaintMapper complaintMapper;
    private final GuideRatingMapper guideRatingMapper;
    private final AgencyInfoMapper agencyInfoMapper;
    private final UserContext userContext;

    private static final String ROLE_AGENCY = "AGENCY";
    private static final String ROLE_ADMIN = "ADMIN";

    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    @Override
    public MonthlyPerformance getMonthlyPerformance(String month, Long agencyId) {
        if (StrUtil.isBlank(month)) {
            throw new BusinessException("月份不能为空");
        }

        Long currentAgencyId = getCurrentAgencyId();
        if (agencyId == null) {
            agencyId = currentAgencyId;
        }

        String role = userContext.getCurrentUserRole();
        if (!ROLE_ADMIN.equals(role) && !agencyId.equals(currentAgencyId)) {
            throw new BusinessException("无权查看其他旅行社数据");
        }

        LambdaQueryWrapper<MonthlyPerformance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyPerformance::getReportMonth, month);
        wrapper.eq(MonthlyPerformance::getAgencyId, agencyId);
        MonthlyPerformance performance = monthlyPerformanceMapper.selectOne(wrapper);

        if (performance == null) {
            performance = calculateMonthlyPerformance(month, agencyId);
        }

        return performance;
    }

    @Override
    public List<MonthlyPerformance> getAgencyRanking(String month) {
        if (StrUtil.isBlank(month)) {
            throw new BusinessException("月份不能为空");
        }

        LambdaQueryWrapper<MonthlyPerformance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyPerformance::getReportMonth, month);
        wrapper.orderByDesc(MonthlyPerformance::getTotalRevenue);
        List<MonthlyPerformance> list = monthlyPerformanceMapper.selectList(wrapper);

        if (list == null || list.isEmpty()) {
            list = generateAgencyRanking(month);
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateMonthlyReport(String month) {
        if (StrUtil.isBlank(month)) {
            throw new BusinessException("月份不能为空");
        }

        LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
        List<AgencyInfo> agencies = agencyInfoMapper.selectList(agencyWrapper);

        if (agencies == null || agencies.isEmpty()) {
            log.warn("没有旅行社数据，无法生成月报");
            return;
        }

        LambdaQueryWrapper<MonthlyPerformance> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(MonthlyPerformance::getReportMonth, month);
        monthlyPerformanceMapper.delete(deleteWrapper);

        List<MonthlyPerformance> performances = new ArrayList<>();
        for (AgencyInfo agency : agencies) {
            MonthlyPerformance performance = calculateMonthlyPerformance(month, agency.getId());
            performance.setAgencyName(agency.getAgencyName());
            performance.setCreateTime(LocalDateTime.now());
            monthlyPerformanceMapper.insert(performance);
            performances.add(performance);
        }

        List<MonthlyPerformance> sorted = performances.stream()
                .sorted(Comparator.comparing(MonthlyPerformance::getTotalRevenue).reversed())
                .collect(Collectors.toList());

        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setRanking(i + 1);
            monthlyPerformanceMapper.updateById(sorted.get(i));
        }

        log.info("月度报表生成成功, 月份: {}, 旅行社数量: {}", month, agencies.size());
    }

    @Override
    public List<MonthlyPerformance> getMyAgencyFinance(Integer year) {
        Long agencyId = getCurrentAgencyId();

        if (year == null) {
            year = LocalDateTime.now().getYear();
        }

        String yearStr = String.valueOf(year);

        LambdaQueryWrapper<MonthlyPerformance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyPerformance::getAgencyId, agencyId);
        wrapper.likeRight(MonthlyPerformance::getReportMonth, yearStr);
        wrapper.orderByAsc(MonthlyPerformance::getReportMonth);

        return monthlyPerformanceMapper.selectList(wrapper);
    }

    private Long getCurrentAgencyId() {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (ROLE_ADMIN.equals(role)) {
            return null;
        }

        if (!ROLE_AGENCY.equals(role)) {
            throw new BusinessException("只有旅行社可以查看财务数据");
        }

        LambdaQueryWrapper<AgencyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgencyInfo::getUserId, userId);
        AgencyInfo agency = agencyInfoMapper.selectOne(wrapper);
        if (agency == null) {
            throw new BusinessException("旅行社信息不存在");
        }
        return agency.getId();
    }

    private MonthlyPerformance calculateMonthlyPerformance(String month, Long agencyId) {
        MonthlyPerformance performance = new MonthlyPerformance();
        performance.setReportMonth(month);
        performance.setAgencyId(agencyId);

        YearMonth yearMonth = YearMonth.parse(month);
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        LambdaQueryWrapper<TravelOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(TravelOrder::getAgencyId, agencyId);
        orderWrapper.ge(TravelOrder::getCreateTime, startOfMonth);
        orderWrapper.le(TravelOrder::getCreateTime, endOfMonth);
        List<TravelOrder> orders = travelOrderMapper.selectList(orderWrapper);

        int orderCount = orders != null ? orders.size() : 0;
        int completedOrders = 0;
        int cancelledOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        if (orders != null) {
            for (TravelOrder order : orders) {
                if (STATUS_COMPLETED.equals(order.getStatus())) {
                    completedOrders++;
                    if (order.getPaidAmount() != null) {
                        totalRevenue = totalRevenue.add(order.getPaidAmount());
                    }
                } else if (STATUS_CANCELLED.equals(order.getStatus())) {
                    cancelledOrders++;
                }
            }
        }

        performance.setOrderCount(orderCount);
        performance.setCompletedOrders(completedOrders);
        performance.setCancelledOrders(cancelledOrders);
        performance.setTotalRevenue(totalRevenue);

        BigDecimal avgOrderAmount = orderCount > 0
                ? totalRevenue.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        performance.setAvgOrderAmount(avgOrderAmount);

        LambdaQueryWrapper<Complaint> complaintWrapper = new LambdaQueryWrapper<>();
        complaintWrapper.eq(Complaint::getAgencyId, agencyId);
        complaintWrapper.ge(Complaint::getCreateTime, startOfMonth);
        complaintWrapper.le(Complaint::getCreateTime, endOfMonth);
        Long complaintCount = complaintMapper.selectCount(complaintWrapper);
        int complaintCountInt = complaintCount != null ? complaintCount.intValue() : 0;
        performance.setComplaintCount(complaintCountInt);

        BigDecimal complaintRate = orderCount > 0
                ? BigDecimal.valueOf(complaintCountInt).divide(BigDecimal.valueOf(orderCount), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        performance.setComplaintRate(complaintRate);

        LambdaQueryWrapper<GuideRating> ratingWrapper = new LambdaQueryWrapper<>();
        ratingWrapper.ge(GuideRating::getCreateTime, startOfMonth);
        ratingWrapper.le(GuideRating::getCreateTime, endOfMonth);
        List<GuideRating> ratings = guideRatingMapper.selectList(ratingWrapper);

        BigDecimal avgRating = BigDecimal.ZERO;
        if (ratings != null && !ratings.isEmpty()) {
            BigDecimal totalRating = BigDecimal.ZERO;
            int count = 0;
            for (GuideRating rating : ratings) {
                if (rating.getOverallScore() != null) {
                    totalRating = totalRating.add(rating.getOverallScore());
                    count++;
                }
            }
            if (count > 0) {
                avgRating = totalRating.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
            }
        }
        performance.setAvgRating(avgRating);

        performance.setNewTourists(0);

        return performance;
    }

    private List<MonthlyPerformance> generateAgencyRanking(String month) {
        LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
        List<AgencyInfo> agencies = agencyInfoMapper.selectList(agencyWrapper);

        if (agencies == null || agencies.isEmpty()) {
            return new ArrayList<>();
        }

        List<MonthlyPerformance> performances = new ArrayList<>();
        for (AgencyInfo agency : agencies) {
            MonthlyPerformance performance = calculateMonthlyPerformance(month, agency.getId());
            performance.setAgencyName(agency.getAgencyName());
            performances.add(performance);
        }

        performances.sort(Comparator.comparing(MonthlyPerformance::getTotalRevenue).reversed());

        for (int i = 0; i < performances.size(); i++) {
            performances.get(i).setRanking(i + 1);
        }

        return performances;
    }
}

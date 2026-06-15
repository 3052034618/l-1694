package com.travel.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.common.ResultCode;
import com.travel.platform.entity.*;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.*;
import com.travel.platform.service.OrderService;
import com.travel.platform.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final TravelOrderMapper travelOrderMapper;
    private final ItineraryPlanMapper itineraryPlanMapper;
    private final ItineraryGuideMapper itineraryGuideMapper;
    private final GuideInfoMapper guideInfoMapper;
    private final AgencyInfoMapper agencyInfoMapper;
    private final TouristInfoMapper touristInfoMapper;
    private final UserContext userContext;

    private static final String STATUS_PENDING_PAYMENT = "PENDING_PAYMENT";
    private static final String STATUS_PAID = "PAID";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private static final String ROLE_TOURIST = "TOURIST";
    private static final String ROLE_AGENCY = "AGENCY";
    private static final String ROLE_GUIDE = "GUIDE";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TravelOrder createOrder(Long planId) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (!ROLE_TOURIST.equals(role)) {
            throw new BusinessException("只有游客可以创建订单");
        }

        ItineraryPlan plan = itineraryPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(ResultCode.PLAN_NOT_EXIST);
        }

        if (!plan.getTouristId().equals(userId)) {
            throw new BusinessException("只能为自己的行程方案创建订单");
        }

        String orderNo = "ORD" + System.currentTimeMillis() + IdUtil.randomUUID().substring(0, 4).toUpperCase();

        TravelOrder order = new TravelOrder();
        order.setOrderNo(orderNo);
        order.setPlanId(planId);
        order.setTouristId(userId);
        order.setTotalAmount(plan.getTotalPrice() != null ? plan.getTotalPrice() : BigDecimal.ZERO);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setRefundAmount(BigDecimal.ZERO);
        order.setPeopleCount(plan.getPeopleCount());
        order.setStartDate(plan.getStartDate());
        order.setEndDate(plan.getEndDate());
        order.setDestination(plan.getDestination());
        order.setStatus(STATUS_PENDING_PAYMENT);
        order.setOrderType("NORMAL");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        LambdaQueryWrapper<ItineraryGuide> guideWrapper = new LambdaQueryWrapper<>();
        guideWrapper.eq(ItineraryGuide::getPlanId, planId);
        ItineraryGuide itineraryGuide = itineraryGuideMapper.selectOne(guideWrapper);
        if (itineraryGuide != null) {
            order.setGuideId(itineraryGuide.getGuideId());
            GuideInfo guide = guideInfoMapper.selectById(itineraryGuide.getGuideId());
            if (guide != null && guide.getAgencyId() != null) {
                order.setAgencyId(guide.getAgencyId());
            }
        }

        travelOrderMapper.insert(order);

        log.info("订单创建成功, 订单号: {}, 方案ID: {}", orderNo, planId);
        return order;
    }

    @Override
    public List<TravelOrder> getOrderList(String status, Integer pageNum, Integer pageSize) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        LambdaQueryWrapper<TravelOrder> wrapper = new LambdaQueryWrapper<>();

        if (ROLE_TOURIST.equals(role)) {
            wrapper.eq(TravelOrder::getTouristId, userId);
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency != null) {
                wrapper.eq(TravelOrder::getAgencyId, agency.getId());
            } else {
                wrapper.eq(TravelOrder::getAgencyId, -1);
            }
        } else if (ROLE_GUIDE.equals(role)) {
            LambdaQueryWrapper<GuideInfo> guideWrapper = new LambdaQueryWrapper<>();
            guideWrapper.eq(GuideInfo::getUserId, userId);
            GuideInfo guide = guideInfoMapper.selectOne(guideWrapper);
            if (guide != null) {
                wrapper.eq(TravelOrder::getGuideId, guide.getId());
            } else {
                wrapper.eq(TravelOrder::getGuideId, -1);
            }
        }

        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(TravelOrder::getStatus, status);
        }

        wrapper.orderByDesc(TravelOrder::getCreateTime);

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            Page<TravelOrder> page = new Page<>(pageNum, pageSize);
            IPage<TravelOrder> result = travelOrderMapper.selectPage(page, wrapper);
            return result.getRecords();
        } else {
            return travelOrderMapper.selectList(wrapper);
        }
    }

    @Override
    public TravelOrder getOrderDetail(Long orderId) {
        TravelOrder order = travelOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (ROLE_TOURIST.equals(role)) {
            if (!order.getTouristId().equals(userId)) {
                throw new BusinessException("无权查看该订单");
            }
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency == null || !agency.getId().equals(order.getAgencyId())) {
                throw new BusinessException("无权查看该订单");
            }
        } else if (ROLE_GUIDE.equals(role)) {
            LambdaQueryWrapper<GuideInfo> guideWrapper = new LambdaQueryWrapper<>();
            guideWrapper.eq(GuideInfo::getUserId, userId);
            GuideInfo guide = guideInfoMapper.selectOne(guideWrapper);
            if (guide == null || !guide.getId().equals(order.getGuideId())) {
                throw new BusinessException("无权查看该订单");
            }
        }

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TravelOrder payOrder(Long orderId, String payMethod) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (!ROLE_TOURIST.equals(role)) {
            throw new BusinessException("只有游客可以支付订单");
        }

        TravelOrder order = travelOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        if (!order.getTouristId().equals(userId)) {
            throw new BusinessException("只能支付自己的订单");
        }

        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(STATUS_PAID);
        order.setPayMethod(payMethod);
        order.setPayTime(LocalDateTime.now());
        order.setPaidAmount(order.getTotalAmount());
        order.setUpdateTime(LocalDateTime.now());

        travelOrderMapper.updateById(order);

        log.info("订单支付成功, 订单号: {}, 支付方式: {}", order.getOrderNo(), payMethod);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long orderId) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (!ROLE_AGENCY.equals(role)) {
            throw new BusinessException("只有旅行社可以确认订单");
        }

        TravelOrder order = travelOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
        agencyWrapper.eq(AgencyInfo::getUserId, userId);
        AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
        if (agency == null || !agency.getId().equals(order.getAgencyId())) {
            throw new BusinessException("无权确认该订单");
        }

        if (!STATUS_PAID.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(STATUS_CONFIRMED);
        order.setUpdateTime(LocalDateTime.now());

        travelOrderMapper.updateById(order);

        if (order.getGuideId() != null) {
            GuideInfo guide = guideInfoMapper.selectById(order.getGuideId());
            if (guide != null && guide.getCurrentLoad() != null && guide.getMaxLoad() != null) {
                guide.setCurrentLoad(guide.getCurrentLoad() + 1);
                guide.setUpdateTime(LocalDateTime.now());
                guideInfoMapper.updateById(guide);
            }
        }

        log.info("订单确认成功, 订单号: {}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        TravelOrder order = travelOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        if (ROLE_TOURIST.equals(role)) {
            if (!order.getTouristId().equals(userId)) {
                throw new BusinessException("只能取消自己的订单");
            }
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency == null || !agency.getId().equals(order.getAgencyId())) {
                throw new BusinessException("无权取消该订单");
            }
        } else {
            throw new BusinessException("无权取消订单");
        }

        if (STATUS_CANCELLED.equals(order.getStatus()) || STATUS_COMPLETED.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        String previousStatus = order.getStatus();
        order.setStatus(STATUS_CANCELLED);
        order.setUpdateTime(LocalDateTime.now());

        if (STATUS_PAID.equals(previousStatus)) {
            order.setRefundAmount(order.getPaidAmount());
        }

        travelOrderMapper.updateById(order);

        if ((STATUS_CONFIRMED.equals(previousStatus) || STATUS_IN_PROGRESS.equals(previousStatus))
                && order.getGuideId() != null) {
            GuideInfo guide = guideInfoMapper.selectById(order.getGuideId());
            if (guide != null && guide.getCurrentLoad() != null && guide.getCurrentLoad() > 0) {
                guide.setCurrentLoad(guide.getCurrentLoad() - 1);
                guide.setUpdateTime(LocalDateTime.now());
                guideInfoMapper.updateById(guide);
            }
        }

        log.info("订单取消成功, 订单号: {}, 原状态: {}", order.getOrderNo(), previousStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long orderId) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (!ROLE_GUIDE.equals(role)) {
            throw new BusinessException("只有导游可以完成订单");
        }

        TravelOrder order = travelOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        LambdaQueryWrapper<GuideInfo> guideWrapper = new LambdaQueryWrapper<>();
        guideWrapper.eq(GuideInfo::getUserId, userId);
        GuideInfo guide = guideInfoMapper.selectOne(guideWrapper);
        if (guide == null || !guide.getId().equals(order.getGuideId())) {
            throw new BusinessException("无权操作该订单");
        }

        if (!STATUS_IN_PROGRESS.equals(order.getStatus()) && !STATUS_CONFIRMED.equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        String previousStatus = order.getStatus();
        order.setStatus(STATUS_COMPLETED);
        order.setUpdateTime(LocalDateTime.now());

        travelOrderMapper.updateById(order);

        if (guide.getCurrentLoad() != null && guide.getCurrentLoad() > 0) {
            guide.setCurrentLoad(guide.getCurrentLoad() - 1);
            guide.setTotalTours(guide.getTotalTours() != null ? guide.getTotalTours() + 1 : 1);
            guide.setUpdateTime(LocalDateTime.now());
            guideInfoMapper.updateById(guide);
        }

        if (order.getTouristId() != null) {
            LambdaQueryWrapper<TouristInfo> touristWrapper = new LambdaQueryWrapper<>();
            touristWrapper.eq(TouristInfo::getUserId, order.getTouristId());
            TouristInfo tourist = touristInfoMapper.selectOne(touristWrapper);
            if (tourist != null) {
                tourist.setTotalOrders(tourist.getTotalOrders() != null ? tourist.getTotalOrders() + 1 : 1);
                tourist.setTotalSpend(tourist.getTotalSpend() != null
                        ? tourist.getTotalSpend().add(order.getTotalAmount())
                        : order.getTotalAmount());
                tourist.setUpdateTime(LocalDateTime.now());
                touristInfoMapper.updateById(tourist);
            }
        }

        log.info("订单完成, 订单号: {}, 原状态: {}", order.getOrderNo(), previousStatus);
    }
}

package com.travel.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.common.ResultCode;
import com.travel.platform.dto.ComplaintDTO;
import com.travel.platform.dto.GuideRatingDTO;
import com.travel.platform.entity.*;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.*;
import com.travel.platform.service.ComplaintService;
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
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintMapper complaintMapper;
    private final GuideRatingMapper guideRatingMapper;
    private final TravelOrderMapper travelOrderMapper;
    private final TouristInfoMapper touristInfoMapper;
    private final GuideInfoMapper guideInfoMapper;
    private final AgencyInfoMapper agencyInfoMapper;
    private final UserContext userContext;

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_ASSIGNED = "ASSIGNED";
    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_CLOSED = "CLOSED";

    private static final String ROLE_TOURIST = "TOURIST";
    private static final String ROLE_AGENCY = "AGENCY";
    private static final String ROLE_GUIDE = "GUIDE";

    private Long getCurrentTouristId() {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();
        if (!ROLE_TOURIST.equals(role)) {
            throw new BusinessException("只有游客可以执行该操作");
        }
        LambdaQueryWrapper<TouristInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TouristInfo::getUserId, userId);
        TouristInfo tourist = touristInfoMapper.selectOne(wrapper);
        if (tourist == null) {
            throw new BusinessException("游客信息不存在");
        }
        return tourist.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Complaint submitComplaint(ComplaintDTO dto) {
        Long touristId = getCurrentTouristId();

        TravelOrder order = travelOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        if (!order.getTouristId().equals(touristId)) {
            throw new BusinessException("只能对自己的订单提交投诉");
        }

        String complaintNo = "CMP" + System.currentTimeMillis() + IdUtil.randomUUID().substring(0, 4).toUpperCase();

        Complaint complaint = new Complaint();
        complaint.setComplaintNo(complaintNo);
        complaint.setOrderId(dto.getOrderId());
        complaint.setTouristId(touristId);
        complaint.setAgencyId(order.getAgencyId());
        complaint.setGuideId(order.getGuideId());
        complaint.setType(dto.getType());
        complaint.setTitle(dto.getTitle());
        complaint.setContent(dto.getContent());
        complaint.setEvidenceImages(dto.getEvidenceImages());
        complaint.setPriority(dto.getPriority() != null ? dto.getPriority() : "NORMAL");
        complaint.setStatus(STATUS_PENDING);
        complaint.setTouristConfirm(0);
        complaint.setCreateTime(LocalDateTime.now());
        complaint.setUpdateTime(LocalDateTime.now());

        complaintMapper.insert(complaint);

        log.info("投诉提交成功, 投诉编号: {}, 订单ID: {}", complaintNo, dto.getOrderId());
        return complaint;
    }

    @Override
    public List<Complaint> getMyComplaints(String status, Integer pageNum, Integer pageSize) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();

        if (ROLE_TOURIST.equals(role)) {
            Long touristId = getCurrentTouristId();
            wrapper.eq(Complaint::getTouristId, touristId);
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency != null) {
                wrapper.eq(Complaint::getAgencyId, agency.getId());
            } else {
                wrapper.eq(Complaint::getAgencyId, -1);
            }
        } else if (ROLE_GUIDE.equals(role)) {
            LambdaQueryWrapper<GuideInfo> guideWrapper = new LambdaQueryWrapper<>();
            guideWrapper.eq(GuideInfo::getUserId, userId);
            GuideInfo guide = guideInfoMapper.selectOne(guideWrapper);
            if (guide != null) {
                wrapper.eq(Complaint::getGuideId, guide.getId());
            } else {
                wrapper.eq(Complaint::getGuideId, -1);
            }
        }

        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Complaint::getStatus, status);
        }

        wrapper.orderByDesc(Complaint::getCreateTime);

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            Page<Complaint> page = new Page<>(pageNum, pageSize);
            IPage<Complaint> result = complaintMapper.selectPage(page, wrapper);
            return result.getRecords();
        } else {
            return complaintMapper.selectList(wrapper);
        }
    }

    @Override
    public Complaint getComplaintDetail(Long id) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            throw new BusinessException("投诉不存在");
        }

        if (ROLE_TOURIST.equals(role)) {
            Long touristId = getCurrentTouristId();
            if (!complaint.getTouristId().equals(touristId)) {
                throw new BusinessException("无权查看该投诉");
            }
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency == null || !agency.getId().equals(complaint.getAgencyId())) {
                throw new BusinessException("无权查看该投诉");
            }
        } else if (ROLE_GUIDE.equals(role)) {
            LambdaQueryWrapper<GuideInfo> guideWrapper = new LambdaQueryWrapper<>();
            guideWrapper.eq(GuideInfo::getUserId, userId);
            GuideInfo guide = guideInfoMapper.selectOne(guideWrapper);
            if (guide == null || !guide.getId().equals(complaint.getGuideId())) {
                throw new BusinessException("无权查看该投诉");
            }
        }

        return complaint;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Complaint handleComplaint(Long id, String handleContent) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (!ROLE_AGENCY.equals(role)) {
            throw new BusinessException("只有旅行社可以处理投诉");
        }

        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            throw new BusinessException("投诉不存在");
        }

        LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
        agencyWrapper.eq(AgencyInfo::getUserId, userId);
        AgencyInfo agency = agencyMapperSelectOne(agencyWrapper);
        if (agency == null || !agency.getId().equals(complaint.getAgencyId())) {
            throw new BusinessException("无权处理该投诉");
        }

        if (!STATUS_PENDING.equals(complaint.getStatus())
                && !STATUS_ASSIGNED.equals(complaint.getStatus())
                && !STATUS_PROCESSING.equals(complaint.getStatus())) {
            throw new BusinessException("投诉状态不正确，无法处理");
        }

        complaint.setHandlerId(userId);
        complaint.setHandleContent(handleContent);
        complaint.setHandleTime(LocalDateTime.now());
        complaint.setStatus(STATUS_COMPLETED);
        complaint.setUpdateTime(LocalDateTime.now());

        complaintMapper.updateById(complaint);

        log.info("投诉处理完成, 投诉ID: {}", id);
        return complaint;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Complaint touristConfirm(Long id, Integer satisfactionScore) {
        Long touristId = getCurrentTouristId();

        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            throw new BusinessException("投诉不存在");
        }

        if (!complaint.getTouristId().equals(touristId)) {
            throw new BusinessException("无权操作该投诉");
        }

        if (!STATUS_COMPLETED.equals(complaint.getStatus())) {
            throw new BusinessException("投诉状态不正确，无法确认");
        }

        if (complaint.getTouristConfirm() != null && complaint.getTouristConfirm() == 1) {
            throw new BusinessException("该投诉已确认");
        }

        complaint.setTouristConfirm(1);
        complaint.setSatisfactionScore(satisfactionScore);
        complaint.setTouristConfirmTime(LocalDateTime.now());
        complaint.setStatus(STATUS_CLOSED);
        complaint.setUpdateTime(LocalDateTime.now());

        complaintMapper.updateById(complaint);

        log.info("游客确认投诉, 投诉ID: {}, 满意度: {}", id, satisfactionScore);
        return complaint;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GuideRating rateGuide(GuideRatingDTO dto) {
        Long touristId = getCurrentTouristId();

        TravelOrder order = travelOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        if (!order.getTouristId().equals(touristId)) {
            throw new BusinessException("只能对自己的订单进行评分");
        }

        LambdaQueryWrapper<GuideRating> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(GuideRating::getOrderId, dto.getOrderId());
        existingWrapper.eq(GuideRating::getTouristId, touristId);
        GuideRating existing = guideRatingMapper.selectOne(existingWrapper);
        if (existing != null) {
            throw new BusinessException("已对该订单进行过评分");
        }

        GuideRating rating = new GuideRating();
        rating.setOrderId(dto.getOrderId());
        rating.setGuideId(dto.getGuideId() != null ? dto.getGuideId() : order.getGuideId());
        rating.setTouristId(touristId);
        rating.setOverallScore(dto.getOverallScore());
        rating.setServiceAttitude(dto.getServiceAttitude());
        rating.setProfessionalLevel(dto.getProfessionalLevel());
        rating.setPunctuality(dto.getPunctuality());
        rating.setExplanationSkill(dto.getExplanationSkill());
        rating.setContent(dto.getContent());
        rating.setImages(dto.getImages());
        rating.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : 0);
        rating.setLikeCount(0);
        rating.setCreateTime(LocalDateTime.now());

        guideRatingMapper.insert(rating);

        updateGuideAvgRating(rating.getGuideId());

        log.info("导游评分成功, 订单ID: {}, 导游ID: {}, 评分: {}", dto.getOrderId(), rating.getGuideId(), dto.getOverallScore());
        return rating;
    }

    private void updateGuideAvgRating(Long guideId) {
        if (guideId == null) {
            return;
        }
        LambdaQueryWrapper<GuideRating> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideRating::getGuideId, guideId);
        List<GuideRating> ratings = guideRatingMapper.selectList(wrapper);
        if (ratings == null || ratings.isEmpty()) {
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (GuideRating r : ratings) {
            if (r.getOverallScore() != null) {
                total = total.add(r.getOverallScore());
            }
        }
        BigDecimal avg = total.divide(BigDecimal.valueOf(ratings.size()), 2, BigDecimal.ROUND_HALF_UP);

        GuideInfo guide = guideInfoMapper.selectById(guideId);
        if (guide != null) {
            guide.setRating(avg);
            guide.setUpdateTime(LocalDateTime.now());
            guideInfoMapper.updateById(guide);
        }
    }
}

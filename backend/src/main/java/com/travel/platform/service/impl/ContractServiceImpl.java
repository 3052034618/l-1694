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
import com.travel.platform.service.ContractService;
import com.travel.platform.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ElectronicContractMapper electronicContractMapper;
    private final TravelOrderMapper travelOrderMapper;
    private final SysUserMapper sysUserMapper;
    private final AgencyInfoMapper agencyInfoMapper;
    private final GuideInfoMapper guideInfoMapper;
    private final UserContext userContext;

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_PENDING_SIGN = "PENDING_SIGN";
    private static final String STATUS_SIGNED = "SIGNED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private static final String ROLE_TOURIST = "TOURIST";
    private static final String ROLE_AGENCY = "AGENCY";
    private static final String ROLE_GUIDE = "GUIDE";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElectronicContract createContract(Long orderId) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        TravelOrder order = travelOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        if (ROLE_TOURIST.equals(role)) {
            if (!order.getTouristId().equals(userId)) {
                throw new BusinessException("只能为自己的订单创建合同");
            }
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency == null || !agency.getId().equals(order.getAgencyId())) {
                throw new BusinessException("无权为该订单创建合同");
            }
        } else {
            throw new BusinessException("无权创建合同");
        }

        LambdaQueryWrapper<ElectronicContract> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(ElectronicContract::getOrderId, orderId)
                .ne(ElectronicContract::getStatus, STATUS_CANCELLED);
        ElectronicContract existContract = electronicContractMapper.selectOne(existWrapper);
        if (existContract != null) {
            throw new BusinessException("该订单已存在有效合同");
        }

        String contractNo = "CON" + System.currentTimeMillis() + IdUtil.randomUUID().substring(0, 4).toUpperCase();

        ElectronicContract contract = new ElectronicContract();
        contract.setContractNo(contractNo);
        contract.setOrderId(orderId);
        contract.setOrderNo(order.getOrderNo());
        contract.setAgencyId(order.getAgencyId());
        contract.setTouristId(order.getTouristId());
        contract.setContractTitle("旅游服务合同 - " + order.getDestination());
        contract.setStatus(STATUS_PENDING_SIGN);
        contract.setSignDeadline(LocalDateTime.now().plusDays(7));
        contract.setCreateTime(LocalDateTime.now());
        contract.setUpdateTime(LocalDateTime.now());

        if (order.getAgencyId() != null) {
            AgencyInfo agency = agencyInfoMapper.selectById(order.getAgencyId());
            if (agency != null) {
                contract.setPartyAName(agency.getAgencyName());
            }
        }

        if (order.getTouristId() != null) {
            SysUser tourist = sysUserMapper.selectById(order.getTouristId());
            if (tourist != null) {
                contract.setPartyBName(tourist.getRealName() != null ? tourist.getRealName() : tourist.getUsername());
            }
        }

        StringBuilder content = new StringBuilder();
        content.append("旅游服务合同\n\n");
        content.append("甲方（旅行社）：").append(contract.getPartyAName() != null ? contract.getPartyAName() : "").append("\n");
        content.append("乙方（游客）：").append(contract.getPartyBName() != null ? contract.getPartyBName() : "").append("\n\n");
        content.append("一、服务内容\n");
        content.append("1. 目的地：").append(order.getDestination() != null ? order.getDestination() : "").append("\n");
        content.append("2. 出行人数：").append(order.getPeopleCount() != null ? order.getPeopleCount() : 0).append("人\n");
        content.append("3. 出发日期：").append(order.getStartDate() != null ? order.getStartDate() : "").append("\n");
        content.append("4. 结束日期：").append(order.getEndDate() != null ? order.getEndDate() : "").append("\n\n");
        content.append("二、费用信息\n");
        content.append("1. 总金额：").append(order.getTotalAmount() != null ? order.getTotalAmount() : "0").append("元\n");
        content.append("2. 支付方式：以实际支付为准\n\n");
        content.append("三、双方权利与义务\n");
        content.append("1. 甲方应按照合同约定提供旅游服务\n");
        content.append("2. 乙方应按时支付费用并遵守旅游行程安排\n");
        content.append("3. 具体条款参照相关法律法规执行\n\n");
        content.append("四、违约责任\n");
        content.append("1. 任何一方违约，应承担相应的违约责任\n");
        content.append("2. 因不可抗力导致合同无法履行的，双方互不承担责任\n\n");
        content.append("五、其他约定\n");
        content.append("1. 本合同自双方签字（盖章）之日起生效\n");
        content.append("2. 本合同一式两份，甲乙双方各执一份，具有同等法律效力\n");

        contract.setContractContent(content.toString());

        electronicContractMapper.insert(contract);

        order.setContractId(contract.getId());
        order.setUpdateTime(LocalDateTime.now());
        travelOrderMapper.updateById(order);

        log.info("合同创建成功, 合同号: {}, 订单号: {}", contractNo, order.getOrderNo());
        return contract;
    }

    @Override
    public ElectronicContract getContractDetail(Long contractId) {
        ElectronicContract contract = electronicContractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException(ResultCode.CONTRACT_NOT_EXIST);
        }

        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (ROLE_TOURIST.equals(role)) {
            if (!contract.getTouristId().equals(userId)) {
                throw new BusinessException("无权查看该合同");
            }
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency == null || !agency.getId().equals(contract.getAgencyId())) {
                throw new BusinessException("无权查看该合同");
            }
        } else if (ROLE_GUIDE.equals(role)) {
            TravelOrder order = travelOrderMapper.selectById(contract.getOrderId());
            if (order == null || !order.getGuideId().equals(getGuideIdByUserId(userId))) {
                throw new BusinessException("无权查看该合同");
            }
        } else {
            throw new BusinessException("无权查看该合同");
        }

        return contract;
    }

    private Long getGuideIdByUserId(Long userId) {
        LambdaQueryWrapper<GuideInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideInfo::getUserId, userId);
        GuideInfo guide = guideInfoMapper.selectOne(wrapper);
        return guide != null ? guide.getId() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElectronicContract signContract(Long contractId, String signature) {
        if (StrUtil.isBlank(signature)) {
            throw new BusinessException("签名不能为空");
        }

        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        ElectronicContract contract = electronicContractMapper.selectById(contractId);
        if (contract == null) {
            throw new BusinessException(ResultCode.CONTRACT_NOT_EXIST);
        }

        if (STATUS_SIGNED.equals(contract.getStatus())) {
            throw new BusinessException(ResultCode.CONTRACT_SIGNED);
        }

        if (STATUS_CANCELLED.equals(contract.getStatus())) {
            throw new BusinessException("合同已取消，无法签署");
        }

        if (!STATUS_PENDING_SIGN.equals(contract.getStatus()) && !STATUS_DRAFT.equals(contract.getStatus())) {
            throw new BusinessException("合同状态不正确");
        }

        boolean isPartyA = false;
        boolean isPartyB = false;

        if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency != null && agency.getId().equals(contract.getAgencyId())) {
                isPartyA = true;
            }
        } else if (ROLE_TOURIST.equals(role)) {
            if (contract.getTouristId().equals(userId)) {
                isPartyB = true;
            }
        }

        if (!isPartyA && !isPartyB) {
            throw new BusinessException("无权签署该合同");
        }

        if (isPartyA) {
            if (StrUtil.isNotBlank(contract.getPartyASignature())) {
                throw new BusinessException("甲方已签署，请勿重复签署");
            }
            contract.setPartyASignature(signature);
            contract.setPartyASignTime(LocalDateTime.now());
            log.info("甲方签署合同, 合同号: {}", contract.getContractNo());
        }

        if (isPartyB) {
            if (StrUtil.isNotBlank(contract.getPartyBSignature())) {
                throw new BusinessException("乙方已签署，请勿重复签署");
            }
            contract.setPartyBSignature(signature);
            contract.setPartyBSignTime(LocalDateTime.now());
            log.info("乙方签署合同, 合同号: {}", contract.getContractNo());
        }

        if (StrUtil.isNotBlank(contract.getPartyASignature())
                && StrUtil.isNotBlank(contract.getPartyBSignature())) {
            contract.setStatus(STATUS_SIGNED);
            log.info("合同签署完成, 合同号: {}", contract.getContractNo());
        } else {
            contract.setStatus(STATUS_PENDING_SIGN);
        }

        contract.setUpdateTime(LocalDateTime.now());
        electronicContractMapper.updateById(contract);

        return contract;
    }

    @Override
    public List<ElectronicContract> getMyContracts(Integer pageNum, Integer pageSize) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        LambdaQueryWrapper<ElectronicContract> wrapper = new LambdaQueryWrapper<>();

        if (ROLE_TOURIST.equals(role)) {
            wrapper.eq(ElectronicContract::getTouristId, userId);
        } else if (ROLE_AGENCY.equals(role)) {
            LambdaQueryWrapper<AgencyInfo> agencyWrapper = new LambdaQueryWrapper<>();
            agencyWrapper.eq(AgencyInfo::getUserId, userId);
            AgencyInfo agency = agencyInfoMapper.selectOne(agencyWrapper);
            if (agency != null) {
                wrapper.eq(ElectronicContract::getAgencyId, agency.getId());
            } else {
                wrapper.eq(ElectronicContract::getAgencyId, -1);
            }
        } else if (ROLE_GUIDE.equals(role)) {
            Long guideId = getGuideIdByUserId(userId);
            if (guideId != null) {
                wrapper.inSql(ElectronicContract::getOrderId,
                        "SELECT id FROM travel_order WHERE guide_id = " + guideId);
            } else {
                return java.util.Collections.emptyList();
            }
        } else {
            return java.util.Collections.emptyList();
        }

        wrapper.orderByDesc(ElectronicContract::getCreateTime);

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            Page<ElectronicContract> page = new Page<>(pageNum, pageSize);
            IPage<ElectronicContract> result = electronicContractMapper.selectPage(page, wrapper);
            return result.getRecords();
        } else {
            return electronicContractMapper.selectList(wrapper);
        }
    }
}

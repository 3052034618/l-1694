package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.entity.SysMessage;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.SysMessageMapper;
import com.travel.platform.service.MessageService;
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
public class MessageServiceImpl implements MessageService {

    private final SysMessageMapper sysMessageMapper;
    private final UserContext userContext;

    @Override
    public List<SysMessage> getMyMessages(String type, Boolean isRead, Integer pageNum, Integer pageSize) {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getReceiverId, userId);

        if (StrUtil.isNotBlank(role)) {
            wrapper.eq(SysMessage::getReceiverRole, role);
        }

        if (StrUtil.isNotBlank(type)) {
            wrapper.eq(SysMessage::getType, type);
        }

        if (isRead != null) {
            wrapper.eq(SysMessage::getIsRead, isRead ? 1 : 0);
        }

        wrapper.orderByDesc(SysMessage::getCreateTime);

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            Page<SysMessage> page = new Page<>(pageNum, pageSize);
            IPage<SysMessage> result = sysMessageMapper.selectPage(page, wrapper);
            return result.getRecords();
        } else {
            return sysMessageMapper.selectList(wrapper);
        }
    }

    @Override
    public SysMessage getMessageDetail(Long id) {
        Long userId = userContext.getCurrentUserId();

        SysMessage message = sysMessageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }

        if (!message.getReceiverId().equals(userId)) {
            throw new BusinessException("无权查看该消息");
        }

        return message;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        Long userId = userContext.getCurrentUserId();

        SysMessage message = sysMessageMapper.selectById(id);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }

        if (!message.getReceiverId().equals(userId)) {
            throw new BusinessException("无权操作该消息");
        }

        if (message.getIsRead() != null && message.getIsRead() == 1) {
            return;
        }

        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());

        sysMessageMapper.updateById(message);

        log.info("消息标记已读, 消息ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead() {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getReceiverId, userId);
        if (StrUtil.isNotBlank(role)) {
            wrapper.eq(SysMessage::getReceiverRole, role);
        }
        wrapper.eq(SysMessage::getIsRead, 0);

        List<SysMessage> messages = sysMessageMapper.selectList(wrapper);
        for (SysMessage message : messages) {
            message.setIsRead(1);
            message.setReadTime(LocalDateTime.now());
            sysMessageMapper.updateById(message);
        }

        log.info("全部消息标记已读, 用户ID: {}, 数量: {}", userId, messages.size());
    }

    @Override
    public Integer getUnreadCount() {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();

        if (userId == null) {
            return 0;
        }

        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getReceiverId, userId);
        if (StrUtil.isNotBlank(role)) {
            wrapper.eq(SysMessage::getReceiverRole, role);
        }
        wrapper.eq(SysMessage::getIsRead, 0);

        Long count = sysMessageMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMessage(Long receiverId, String receiverRole, String type, String title, String content,
                            String relatedType, Long relatedId, String voucherUrl) {
        SysMessage message = new SysMessage();
        message.setReceiverId(receiverId);
        message.setReceiverRole(receiverRole);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedType(relatedType);
        message.setRelatedId(relatedId);
        message.setIsRead(0);
        message.setPushStatus("PENDING");
        message.setHasVoucher(StrUtil.isNotBlank(voucherUrl) ? 1 : 0);
        message.setVoucherUrl(voucherUrl);
        message.setCreateTime(LocalDateTime.now());

        sysMessageMapper.insert(message);

        log.info("发送消息成功, 接收者ID: {}, 类型: {}, 标题: {}", receiverId, type, title);
    }
}

package com.travel.platform.service;

import com.travel.platform.entity.SysMessage;

import java.util.List;

public interface MessageService {

    List<SysMessage> getMyMessages(String type, Boolean isRead, Integer pageNum, Integer pageSize);

    SysMessage getMessageDetail(Long id);

    void markAsRead(Long id);

    void markAllAsRead();

    Integer getUnreadCount();

    void sendMessage(Long receiverId, String receiverRole, String type, String title, String content,
                     String relatedType, Long relatedId, String voucherUrl);
}

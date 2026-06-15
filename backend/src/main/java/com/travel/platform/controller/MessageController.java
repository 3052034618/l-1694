package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.entity.SysMessage;
import com.travel.platform.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public Result<List<SysMessage>> getMyMessages(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean isRead,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<SysMessage> messages = messageService.getMyMessages(type, isRead, pageNum, pageSize);
        return Result.success(messages);
    }

    @GetMapping("/{id}")
    public Result<SysMessage> getMessageDetail(@PathVariable Long id) {
        SysMessage message = messageService.getMessageDetail(id);
        return Result.success(message);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success("标记已读成功", null);
    }

    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        messageService.markAllAsRead();
        return Result.success("全部已读成功", null);
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Integer count = messageService.getUnreadCount();
        return Result.success(count);
    }
}

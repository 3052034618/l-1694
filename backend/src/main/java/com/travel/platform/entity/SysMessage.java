package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_message")
public class SysMessage implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long receiverId;

    private String receiverRole;

    private String type;

    private String title;

    private String content;

    private String relatedType;

    private Long relatedId;

    private Integer isRead;

    private LocalDateTime readTime;

    private String pushStatus;

    private LocalDateTime pushTime;

    private Integer hasVoucher;

    private String voucherUrl;

    private LocalDateTime createTime;
}

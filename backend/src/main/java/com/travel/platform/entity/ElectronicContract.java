package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("electronic_contract")
public class ElectronicContract implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String contractNo;

    private Long orderId;

    private String orderNo;

    private Long agencyId;

    private Long touristId;

    private String contractTitle;

    private String contractContent;

    private Long templateId;

    private String partyAName;

    private String partyASignature;

    private LocalDateTime partyASignTime;

    private String partyBName;

    private String partyBSignature;

    private LocalDateTime partyBSignTime;

    private String status;

    private LocalDateTime signDeadline;

    private String contractFile;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

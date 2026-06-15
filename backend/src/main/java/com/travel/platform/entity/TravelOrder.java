package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("travel_order")
public class TravelOrder implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long planId;

    private Long touristId;

    private Long agencyId;

    private Long guideId;

    private String orderType;

    private BigDecimal totalAmount;

    private BigDecimal paidAmount;

    private BigDecimal discountAmount;

    private BigDecimal refundAmount;

    private Integer peopleCount;

    private LocalDate startDate;

    private LocalDate endDate;

    private String destination;

    private String status;

    private LocalDateTime payTime;

    private String payMethod;

    private Long contractId;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("itinerary_guide")
public class ItineraryGuide implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    private Long guideId;

    private String guideName;

    private BigDecimal serviceFee;

    private Integer serviceDays;

    private String status;

    private LocalDateTime createTime;
}

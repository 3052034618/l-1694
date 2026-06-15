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
@TableName("itinerary_plan")
public class ItineraryPlan implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String planNo;

    private Long touristId;

    private String destination;

    private String departureCity;

    private Integer peopleCount;

    private BigDecimal budget;

    private Integer travelDays;

    private LocalDate startDate;

    private LocalDate endDate;

    private String preferences;

    private BigDecimal totalPrice;

    private BigDecimal hotelTotalPrice;

    private BigDecimal scenicTotalPrice;

    private BigDecimal transportTotalPrice;

    private BigDecimal guideTotalPrice;

    private BigDecimal otherFee;

    private String status;

    private BigDecimal matchScore;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

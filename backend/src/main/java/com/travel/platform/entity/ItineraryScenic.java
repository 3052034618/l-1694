package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("itinerary_scenic")
public class ItineraryScenic implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    private Long dayId;

    private Long scenicId;

    private String scenicName;

    private LocalDateTime visitTime;

    private Integer durationMinutes;

    private BigDecimal ticketPrice;

    private Integer quantity;

    private BigDecimal subtotal;

    private String timePeriod;

    private Integer sortOrder;

    private LocalDateTime createTime;
}

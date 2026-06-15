package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("itinerary_transport")
public class ItineraryTransport implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    private Long dayId;

    private Long transportId;

    private String transportType;

    private String transportNo;

    private Integer isDeparture;

    private Integer isReturn;

    private BigDecimal ticketPrice;

    private Integer quantity;

    private BigDecimal subtotal;

    private LocalDateTime createTime;
}

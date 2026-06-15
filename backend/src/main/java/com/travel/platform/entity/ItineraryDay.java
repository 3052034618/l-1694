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
@TableName("itinerary_day")
public class ItineraryDay implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;

    private Integer dayNum;

    private LocalDate date;

    private String title;

    private String description;

    private String morningActivity;

    private String afternoonActivity;

    private String eveningActivity;

    private Integer breakfastIncluded;

    private Integer lunchIncluded;

    private Integer dinnerIncluded;

    private Long hotelId;

    private Long hotelRoomId;

    private BigDecimal hotelPrice;

    private Integer sortOrder;

    private LocalDateTime createTime;
}

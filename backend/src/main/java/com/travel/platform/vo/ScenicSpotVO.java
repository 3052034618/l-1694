package com.travel.platform.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScenicSpotVO {

    private Long id;

    private String name;

    private String city;

    private String address;

    private String level;

    private String category;

    private String description;

    private String coverImage;

    private BigDecimal ticketPrice;

    private String openTime;

    private BigDecimal playHours;

    private Integer popularity;

    private BigDecimal rating;

    private String tags;

    private String timePeriod;

    private Integer durationMinutes;

    private BigDecimal subtotal;
}

package com.travel.platform.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GuideInfoVO {

    private Long id;

    private Long userId;

    private String guideNo;

    private Long agencyId;

    private String agencyName;

    private String realName;

    private String avatar;

    private Integer age;

    private Integer gender;

    private Integer experience;

    private String languages;

    private String specialty;

    private String intro;

    private BigDecimal rating;

    private Integer totalTours;

    private Integer currentLoad;

    private Integer maxLoad;

    private BigDecimal serviceFee;

    private Integer serviceDays;

    private String status;
}

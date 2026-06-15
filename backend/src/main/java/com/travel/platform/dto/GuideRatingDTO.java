package com.travel.platform.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GuideRatingDTO {

    private Long orderId;

    private Long guideId;

    private BigDecimal overallScore;

    private BigDecimal serviceAttitude;

    private BigDecimal professionalLevel;

    private BigDecimal punctuality;

    private BigDecimal explanationSkill;

    private String content;

    private String images;

    private Integer isAnonymous;
}

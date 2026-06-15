package com.travel.platform.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ItineraryGenerateDTO {

    @NotBlank(message = "目的地不能为空")
    private String destination;

    private String departureCity;

    @NotNull(message = "人数不能为空")
    private Integer peopleCount;

    @NotNull(message = "预算不能为空")
    private BigDecimal budget;

    @NotNull(message = "旅行天数不能为空")
    private Integer travelDays;

    private String startDate;

    private String endDate;

    private List<String> preferences;

    private String hotelLevel;

    private String transportType;

    private Boolean needGuide;
}

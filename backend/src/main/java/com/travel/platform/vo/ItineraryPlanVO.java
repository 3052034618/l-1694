package com.travel.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ItineraryPlanVO {

    private Long id;

    private String planNo;

    private String destination;

    private String departureCity;

    private Integer peopleCount;

    private BigDecimal budget;

    private Integer travelDays;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal totalPrice;

    private BigDecimal hotelTotalPrice;

    private BigDecimal scenicTotalPrice;

    private BigDecimal transportTotalPrice;

    private BigDecimal guideTotalPrice;

    private BigDecimal otherFee;

    private BigDecimal matchScore;

    private String status;

    private List<ItineraryDayVO> days;

    private GuideInfoVO guide;

    private TransportVO departureTransport;

    private TransportVO returnTransport;
}

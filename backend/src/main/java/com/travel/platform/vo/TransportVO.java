package com.travel.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransportVO {

    private Long id;

    private String type;

    private String transportNo;

    private String departureCity;

    private String arrivalCity;

    private String departureStation;

    private String arrivalStation;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    private Integer durationMinutes;

    private BigDecimal price;

    private String carrier;

    private Integer isDeparture;

    private Integer isReturn;

    private BigDecimal subtotal;
}

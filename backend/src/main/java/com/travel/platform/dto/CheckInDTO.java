package com.travel.platform.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CheckInDTO {

    private Long taskId;

    private Long scenicId;

    private String scenicName;

    private String checkInType;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String locationAddress;

    private String photo;

    private String remark;

    private Integer peoplePresent;
}

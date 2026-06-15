package com.travel.platform.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ItineraryDayVO {

    private Long id;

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

    private String hotelName;

    private Long hotelRoomId;

    private String roomType;

    private BigDecimal hotelPrice;

    private List<ScenicSpotVO> scenics;
}

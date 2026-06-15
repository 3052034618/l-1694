package com.travel.platform.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelVO {

    private Long id;

    private String name;

    private String city;

    private String address;

    private Integer starLevel;

    private String category;

    private String description;

    private String coverImage;

    private BigDecimal rating;

    private Long roomId;

    private String roomType;

    private BigDecimal pricePerNight;

    private Integer maxGuests;

    private Integer breakfastIncluded;
}

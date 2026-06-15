package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("hotel_room")
public class HotelRoom implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hotelId;

    private String roomType;

    private String bedType;

    private Integer roomSize;

    private Integer maxGuests;

    private BigDecimal pricePerNight;

    private Integer totalRooms;

    private Integer availableRooms;

    private Integer breakfastIncluded;

    private String images;

    private String description;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

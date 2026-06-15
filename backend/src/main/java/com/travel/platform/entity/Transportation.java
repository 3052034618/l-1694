package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("transportation")
public class Transportation implements Serializable {

    @TableId(type = IdType.AUTO)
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

    private Integer totalSeats;

    private Integer availableSeats;

    private String carrier;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

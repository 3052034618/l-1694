package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("hotel")
public class Hotel implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String city;

    private String address;

    private Integer starLevel;

    private String category;

    private String description;

    private String coverImage;

    private String images;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String phone;

    private String facilities;

    private BigDecimal rating;

    private Integer reviewCount;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

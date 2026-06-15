package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tourist_info")
public class TouristInfo implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String idCard;

    private Integer age;

    private Integer gender;

    private String address;

    private String preferenceTags;

    private Integer totalOrders;

    private BigDecimal totalSpend;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

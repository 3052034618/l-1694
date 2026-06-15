package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("agency_info")
public class AgencyInfo implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String agencyName;

    private String licenseNo;

    private String legalPerson;

    private String contactPhone;

    private String address;

    private String description;

    private String logo;

    private BigDecimal rating;

    private Integer totalOrders;

    private BigDecimal complaintRate;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

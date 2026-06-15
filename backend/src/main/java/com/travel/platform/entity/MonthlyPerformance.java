package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("monthly_performance")
public class MonthlyPerformance implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String reportMonth;

    private Long agencyId;

    private String agencyName;

    private Integer orderCount;

    private BigDecimal totalRevenue;

    private BigDecimal avgOrderAmount;

    private Integer completedOrders;

    private Integer cancelledOrders;

    private Integer complaintCount;

    private BigDecimal complaintRate;

    private BigDecimal avgRating;

    private Integer newTourists;

    private Integer ranking;

    private LocalDateTime createTime;
}

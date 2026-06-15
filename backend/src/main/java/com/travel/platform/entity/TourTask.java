package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("tour_task")
public class TourTask implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskNo;

    private Long orderId;

    private Long guideId;

    private Long planId;

    private String tourName;

    private Integer peopleCount;

    private LocalDate startDate;

    private LocalDate endDate;

    private String destination;

    private String status;

    private LocalDateTime acceptTime;

    private LocalDateTime startTime;

    private LocalDateTime completeTime;

    private Integer currentDay;

    private Integer progress;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

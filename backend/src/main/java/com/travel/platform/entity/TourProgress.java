package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("tour_progress")
public class TourProgress implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Integer totalDays;

    private Integer currentDay;

    private Integer totalScenics;

    private Integer visitedScenics;

    private Integer overallProgress;

    private String dayProgress;

    private LocalDateTime lastUpdateTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

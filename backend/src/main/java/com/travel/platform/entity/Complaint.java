package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("complaint")
public class Complaint implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String complaintNo;

    private Long orderId;

    private Long touristId;

    private Long agencyId;

    private Long guideId;

    private String type;

    private String title;

    private String content;

    private String evidenceImages;

    private String priority;

    private String status;

    private Long handlerId;

    private String handleContent;

    private LocalDateTime handleTime;

    private Integer touristConfirm;

    private LocalDateTime touristConfirmTime;

    private Integer satisfactionScore;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

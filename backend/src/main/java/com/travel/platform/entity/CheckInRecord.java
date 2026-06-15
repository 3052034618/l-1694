package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("check_in_record")
public class CheckInRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long guideId;

    private Long scenicId;

    private String scenicName;

    private Integer dayNum;

    private LocalDateTime checkInTime;

    private String checkInType;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String locationAddress;

    private String photo;

    private String remark;

    private Integer peoplePresent;

    private LocalDateTime createTime;
}

package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("guide_info")
public class GuideInfo implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String guideNo;

    private Long agencyId;

    private Integer age;

    private Integer gender;

    private Integer experience;

    private String languages;

    private String specialty;

    private String intro;

    private BigDecimal rating;

    private Integer totalTours;

    private Integer currentLoad;

    private Integer maxLoad;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

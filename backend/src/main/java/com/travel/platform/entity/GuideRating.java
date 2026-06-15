package com.travel.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("guide_rating")
public class GuideRating implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long guideId;

    private Long touristId;

    private BigDecimal overallScore;

    private BigDecimal serviceAttitude;

    private BigDecimal professionalLevel;

    private BigDecimal punctuality;

    private BigDecimal explanationSkill;

    private String content;

    private String images;

    private Integer isAnonymous;

    private Integer likeCount;

    private LocalDateTime createTime;
}

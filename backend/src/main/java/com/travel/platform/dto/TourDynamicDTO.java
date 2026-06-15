package com.travel.platform.dto;

import lombok.Data;

@Data
public class TourDynamicDTO {

    private Long taskId;

    private Long scenicId;

    private String scenicName;

    private String content;

    private String images;
}

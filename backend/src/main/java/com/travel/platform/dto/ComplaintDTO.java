package com.travel.platform.dto;

import lombok.Data;

@Data
public class ComplaintDTO {

    private Long orderId;

    private String type;

    private String title;

    private String content;

    private String evidenceImages;

    private String priority;
}

package com.travel.platform.service;

import com.travel.platform.dto.ComplaintDTO;
import com.travel.platform.dto.GuideRatingDTO;
import com.travel.platform.entity.Complaint;
import com.travel.platform.entity.GuideRating;

import java.util.List;

public interface ComplaintService {

    Complaint submitComplaint(ComplaintDTO dto);

    List<Complaint> getMyComplaints(String status, Integer pageNum, Integer pageSize);

    Complaint getComplaintDetail(Long id);

    Complaint handleComplaint(Long id, String handleContent);

    Complaint touristConfirm(Long id, Integer satisfactionScore);

    GuideRating rateGuide(GuideRatingDTO dto);
}

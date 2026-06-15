package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.dto.ComplaintDTO;
import com.travel.platform.dto.GuideRatingDTO;
import com.travel.platform.entity.Complaint;
import com.travel.platform.entity.GuideRating;
import com.travel.platform.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping("/complaints")
    public Result<Complaint> submitComplaint(@RequestBody ComplaintDTO dto) {
        Complaint complaint = complaintService.submitComplaint(dto);
        return Result.success("投诉提交成功", complaint);
    }

    @GetMapping("/complaints")
    public Result<List<Complaint>> getMyComplaints(
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<Complaint> complaints = complaintService.getMyComplaints(status, pageNum, pageSize);
        return Result.success(complaints);
    }

    @GetMapping("/complaints/{id}")
    public Result<Complaint> getComplaintDetail(@PathVariable Long id) {
        Complaint complaint = complaintService.getComplaintDetail(id);
        return Result.success(complaint);
    }

    @PostMapping("/complaints/{id}/handle")
    public Result<Complaint> handleComplaint(@PathVariable Long id, @RequestParam String handleContent) {
        Complaint complaint = complaintService.handleComplaint(id, handleContent);
        return Result.success("投诉处理完成", complaint);
    }

    @PostMapping("/complaints/{id}/confirm")
    public Result<Complaint> touristConfirm(@PathVariable Long id, @RequestParam Integer satisfactionScore) {
        Complaint complaint = complaintService.touristConfirm(id, satisfactionScore);
        return Result.success("确认成功", complaint);
    }

    @PostMapping("/guide-ratings")
    public Result<GuideRating> rateGuide(@RequestBody GuideRatingDTO dto) {
        GuideRating rating = complaintService.rateGuide(dto);
        return Result.success("评分成功", rating);
    }
}

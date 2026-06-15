package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.dto.CheckInDTO;
import com.travel.platform.dto.TourDynamicDTO;
import com.travel.platform.entity.CheckInRecord;
import com.travel.platform.entity.TourDynamic;
import com.travel.platform.entity.TourProgress;
import com.travel.platform.entity.TourTask;
import com.travel.platform.service.TourService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tour")
@RequiredArgsConstructor
public class TourController {

    private final TourService tourService;

    @GetMapping("/tasks")
    public Result<List<TourTask>> getTaskList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<TourTask> tasks = tourService.getTaskList(status, pageNum, pageSize);
        return Result.success(tasks);
    }

    @GetMapping("/tasks/{id}")
    public Result<TourTask> getTaskDetail(@PathVariable Long id) {
        TourTask task = tourService.getTaskDetail(id);
        return Result.success(task);
    }

    @PostMapping("/tasks/{id}/accept")
    public Result<TourTask> acceptTask(@PathVariable Long id) {
        TourTask task = tourService.acceptTask(id);
        return Result.success("任务领取成功", task);
    }

    @PostMapping("/check-in")
    public Result<CheckInRecord> checkIn(@RequestBody CheckInDTO dto) {
        CheckInRecord record = tourService.checkIn(dto);
        return Result.success("签到成功", record);
    }

    @PostMapping("/dynamics")
    public Result<TourDynamic> publishDynamic(@RequestBody TourDynamicDTO dto) {
        TourDynamic dynamic = tourService.publishDynamic(dto);
        return Result.success("动态发布成功", dynamic);
    }

    @GetMapping("/tasks/{id}/progress")
    public Result<TourProgress> getProgress(@PathVariable Long id) {
        TourProgress progress = tourService.getProgress(id);
        return Result.success(progress);
    }

    @PostMapping("/tasks/{id}/complete")
    public Result<TourTask> completeTask(@PathVariable Long id) {
        TourTask task = tourService.completeTask(id);
        return Result.success("任务完成", task);
    }
}

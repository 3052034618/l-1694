package com.travel.platform.service;

import com.travel.platform.dto.CheckInDTO;
import com.travel.platform.dto.TourDynamicDTO;
import com.travel.platform.entity.CheckInRecord;
import com.travel.platform.entity.TourDynamic;
import com.travel.platform.entity.TourProgress;
import com.travel.platform.entity.TourTask;

import java.util.List;

public interface TourService {

    List<TourTask> getTaskList(String status, Integer pageNum, Integer pageSize);

    TourTask getTaskDetail(Long taskId);

    TourTask acceptTask(Long taskId);

    CheckInRecord checkIn(CheckInDTO dto);

    TourDynamic publishDynamic(TourDynamicDTO dto);

    TourProgress getProgress(Long taskId);

    TourTask completeTask(Long taskId);
}

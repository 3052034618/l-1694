package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.dto.CheckInDTO;
import com.travel.platform.dto.TourDynamicDTO;
import com.travel.platform.entity.*;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.*;
import com.travel.platform.service.TourService;
import com.travel.platform.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourServiceImpl implements TourService {

    private final TourTaskMapper tourTaskMapper;
    private final CheckInRecordMapper checkInRecordMapper;
    private final TourDynamicMapper tourDynamicMapper;
    private final TourProgressMapper tourProgressMapper;
    private final GuideInfoMapper guideInfoMapper;
    private final UserContext userContext;

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_ACCEPTED = "ACCEPTED";
    private static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    private static final String ROLE_GUIDE = "GUIDE";

    private Long getCurrentGuideId() {
        Long userId = userContext.getCurrentUserId();
        String role = userContext.getCurrentUserRole();
        if (!ROLE_GUIDE.equals(role)) {
            throw new BusinessException("只有导游可以执行该操作");
        }
        LambdaQueryWrapper<GuideInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideInfo::getUserId, userId);
        GuideInfo guide = guideInfoMapper.selectOne(wrapper);
        if (guide == null) {
            throw new BusinessException("导游信息不存在");
        }
        return guide.getId();
    }

    @Override
    public List<TourTask> getTaskList(String status, Integer pageNum, Integer pageSize) {
        Long guideId = getCurrentGuideId();

        LambdaQueryWrapper<TourTask> wrapper = new LambdaQueryWrapper<>();

        if (STATUS_PENDING.equals(status)) {
            wrapper.isNull(TourTask::getGuideId);
            wrapper.eq(TourTask::getStatus, STATUS_PENDING);
        } else {
            wrapper.eq(TourTask::getGuideId, guideId);
            if (StrUtil.isNotBlank(status)) {
                wrapper.eq(TourTask::getStatus, status);
            }
        }

        wrapper.orderByDesc(TourTask::getCreateTime);

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            Page<TourTask> page = new Page<>(pageNum, pageSize);
            IPage<TourTask> result = tourTaskMapper.selectPage(page, wrapper);
            return result.getRecords();
        } else {
            return tourTaskMapper.selectList(wrapper);
        }
    }

    @Override
    public TourTask getTaskDetail(Long taskId) {
        getCurrentGuideId();
        TourTask task = tourTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TourTask acceptTask(Long taskId) {
        Long guideId = getCurrentGuideId();

        TourTask task = tourTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        if (!STATUS_PENDING.equals(task.getStatus())) {
            throw new BusinessException("任务状态不正确，无法领取");
        }

        if (task.getGuideId() != null) {
            throw new BusinessException("该任务已被领取");
        }

        task.setGuideId(guideId);
        task.setStatus(STATUS_ACCEPTED);
        task.setAcceptTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());

        tourTaskMapper.updateById(task);

        TourProgress progress = new TourProgress();
        progress.setTaskId(taskId);
        progress.setCurrentDay(1);
        progress.setVisitedScenics(0);
        progress.setOverallProgress(0);
        progress.setLastUpdateTime(LocalDateTime.now());
        progress.setCreateTime(LocalDateTime.now());
        progress.setUpdateTime(LocalDateTime.now());
        tourProgressMapper.insert(progress);

        log.info("导游领取任务成功, 任务ID: {}, 导游ID: {}", taskId, guideId);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckInRecord checkIn(CheckInDTO dto) {
        Long guideId = getCurrentGuideId();

        TourTask task = tourTaskMapper.selectById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        if (!STATUS_ACCEPTED.equals(task.getStatus()) && !STATUS_IN_PROGRESS.equals(task.getStatus())) {
            throw new BusinessException("任务状态不正确，无法签到");
        }

        if (!task.getGuideId().equals(guideId)) {
            throw new BusinessException("无权操作该任务");
        }

        if (STATUS_ACCEPTED.equals(task.getStatus())) {
            task.setStatus(STATUS_IN_PROGRESS);
            task.setStartTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
            tourTaskMapper.updateById(task);
        }

        CheckInRecord record = new CheckInRecord();
        record.setTaskId(dto.getTaskId());
        record.setGuideId(guideId);
        record.setScenicId(dto.getScenicId());
        record.setScenicName(dto.getScenicName());
        record.setDayNum(task.getCurrentDay() != null ? task.getCurrentDay() : 1);
        record.setCheckInTime(LocalDateTime.now());
        record.setCheckInType(dto.getCheckInType());
        record.setLatitude(dto.getLatitude());
        record.setLongitude(dto.getLongitude());
        record.setLocationAddress(dto.getLocationAddress());
        record.setPhoto(dto.getPhoto());
        record.setRemark(dto.getRemark());
        record.setPeoplePresent(dto.getPeoplePresent());
        record.setCreateTime(LocalDateTime.now());

        checkInRecordMapper.insert(record);

        updateProgress(dto.getTaskId());

        log.info("景点签到成功, 任务ID: {}, 景点ID: {}", dto.getTaskId(), dto.getScenicId());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TourDynamic publishDynamic(TourDynamicDTO dto) {
        Long guideId = getCurrentGuideId();

        TourTask task = tourTaskMapper.selectById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        if (!STATUS_ACCEPTED.equals(task.getStatus()) && !STATUS_IN_PROGRESS.equals(task.getStatus())) {
            throw new BusinessException("任务状态不正确，无法发布动态");
        }

        if (!task.getGuideId().equals(guideId)) {
            throw new BusinessException("无权操作该任务");
        }

        TourDynamic dynamic = new TourDynamic();
        dynamic.setTaskId(dto.getTaskId());
        dynamic.setGuideId(guideId);
        dynamic.setDayNum(task.getCurrentDay() != null ? task.getCurrentDay() : 1);
        dynamic.setScenicId(dto.getScenicId());
        dynamic.setScenicName(dto.getScenicName());
        dynamic.setContent(dto.getContent());
        dynamic.setImages(dto.getImages());
        dynamic.setLikeCount(0);
        dynamic.setCommentCount(0);
        dynamic.setCreateTime(LocalDateTime.now());
        dynamic.setUpdateTime(LocalDateTime.now());

        tourDynamicMapper.insert(dynamic);

        log.info("发布动态成功, 任务ID: {}, 动态ID: {}", dto.getTaskId(), dynamic.getId());
        return dynamic;
    }

    @Override
    public TourProgress getProgress(Long taskId) {
        getCurrentGuideId();

        TourTask task = tourTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        LambdaQueryWrapper<TourProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TourProgress::getTaskId, taskId);
        TourProgress progress = tourProgressMapper.selectOne(wrapper);
        if (progress == null) {
            progress = new TourProgress();
            progress.setTaskId(taskId);
            progress.setCurrentDay(task.getCurrentDay() != null ? task.getCurrentDay() : 1);
            progress.setProgress(task.getProgress() != null ? task.getProgress() : 0);
        }
        return progress;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TourTask completeTask(Long taskId) {
        Long guideId = getCurrentGuideId();

        TourTask task = tourTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        if (!task.getGuideId().equals(guideId)) {
            throw new BusinessException("无权操作该任务");
        }

        if (!STATUS_IN_PROGRESS.equals(task.getStatus()) && !STATUS_ACCEPTED.equals(task.getStatus())) {
            throw new BusinessException("任务状态不正确，无法完成");
        }

        task.setStatus(STATUS_COMPLETED);
        task.setCompleteTime(LocalDateTime.now());
        task.setProgress(100);
        task.setUpdateTime(LocalDateTime.now());

        tourTaskMapper.updateById(task);

        LambdaQueryWrapper<TourProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TourProgress::getTaskId, taskId);
        TourProgress progress = tourProgressMapper.selectOne(wrapper);
        if (progress != null) {
            progress.setOverallProgress(100);
            progress.setLastUpdateTime(LocalDateTime.now());
            progress.setUpdateTime(LocalDateTime.now());
            tourProgressMapper.updateById(progress);
        }

        log.info("任务完成, 任务ID: {}", taskId);
        return task;
    }

    private void updateProgress(Long taskId) {
        LambdaQueryWrapper<TourProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TourProgress::getTaskId, taskId);
        TourProgress progress = tourProgressMapper.selectOne(wrapper);
        if (progress != null) {
            int visited = progress.getVisitedScenics() != null ? progress.getVisitedScenics() + 1 : 1;
            progress.setVisitedScenics(visited);
            int total = progress.getTotalScenics() != null ? progress.getTotalScenics() : 10;
            int overall = (int) ((visited * 100.0) / total);
            progress.setOverallProgress(Math.min(overall, 100));
            progress.setLastUpdateTime(LocalDateTime.now());
            progress.setUpdateTime(LocalDateTime.now());
            tourProgressMapper.updateById(progress);

            TourTask task = tourTaskMapper.selectById(taskId);
            if (task != null) {
                task.setProgress(Math.min(overall, 100));
                task.setUpdateTime(LocalDateTime.now());
                tourTaskMapper.updateById(task);
            }
        }
    }
}

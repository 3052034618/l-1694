package com.travel.platform.service;

import com.travel.platform.dto.ItineraryGenerateDTO;
import com.travel.platform.vo.ItineraryPlanVO;

import java.util.List;

public interface ItineraryService {

    List<ItineraryPlanVO> generateItinerary(ItineraryGenerateDTO dto);

    ItineraryPlanVO getPlanDetail(Long planId);

    List<ItineraryPlanVO> getMyPlans();

    ItineraryPlanVO savePlan(ItineraryGenerateDTO dto);

    void confirmPlan(Long planId);
}

package com.travel.platform.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.platform.common.ResultCode;
import com.travel.platform.dto.ItineraryGenerateDTO;
import com.travel.platform.entity.*;
import com.travel.platform.exception.BusinessException;
import com.travel.platform.mapper.*;
import com.travel.platform.service.ItineraryService;
import com.travel.platform.utils.UserContext;
import com.travel.platform.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItineraryServiceImpl implements ItineraryService {

    private final ScenicSpotMapper scenicSpotMapper;
    private final HotelMapper hotelMapper;
    private final HotelRoomMapper hotelRoomMapper;
    private final TransportationMapper transportationMapper;
    private final GuideInfoMapper guideInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final AgencyInfoMapper agencyInfoMapper;
    private final ItineraryPlanMapper itineraryPlanMapper;
    private final ItineraryDayMapper itineraryDayMapper;
    private final ItineraryScenicMapper itineraryScenicMapper;
    private final ItineraryTransportMapper itineraryTransportMapper;
    private final ItineraryGuideMapper itineraryGuideMapper;
    private final UserContext userContext;

    private static final BigDecimal GUIDE_DAILY_FEE = new BigDecimal("300");
    private static final BigDecimal OTHER_FEE_RATE = new BigDecimal("0.05");

    @Override
    public List<ItineraryPlanVO> generateItinerary(ItineraryGenerateDTO dto) {
        log.info("开始生成行程方案, 目的地: {}, 人数: {}, 预算: {}, 天数: {}", 
                dto.getDestination(), dto.getPeopleCount(), dto.getBudget(), dto.getTravelDays());

        List<ScenicSpot> scenicSpots = getScenicSpotsByCity(dto.getDestination());
        if (CollUtil.isEmpty(scenicSpots)) {
            throw new BusinessException("目的地暂无景点数据");
        }

        List<Hotel> hotels = getHotelsByCity(dto.getDestination());
        List<HotelRoom> hotelRooms = CollUtil.isNotEmpty(hotels) 
                ? getHotelRoomsByHotelIds(hotels.stream().map(Hotel::getId).collect(Collectors.toList()))
                : Collections.emptyList();

        List<Transportation> departTransportations = Collections.emptyList();
        List<Transportation> returnTransportations = Collections.emptyList();
        if (StrUtil.isNotBlank(dto.getDepartureCity()) && !dto.getDepartureCity().equals(dto.getDestination())) {
            departTransportations = getTransportations(dto.getDepartureCity(), dto.getDestination(), dto.getStartDate());
            returnTransportations = getTransportations(dto.getDestination(), dto.getDepartureCity(), dto.getEndDate());
        }

        List<GuideInfo> guides = getAvailableGuides();

        List<ItineraryPlanVO> plans = new ArrayList<>();

        plans.add(generateBudgetPlan(dto, scenicSpots, hotels, hotelRooms, departTransportations, returnTransportations, guides));
        plans.add(generateComfortPlan(dto, scenicSpots, hotels, hotelRooms, departTransportations, returnTransportations, guides));
        plans.add(generatePremiumPlan(dto, scenicSpots, hotels, hotelRooms, departTransportations, returnTransportations, guides));

        plans.sort((a, b) -> b.getMatchScore().compareTo(a.getMatchScore()));

        log.info("行程方案生成完成, 共{}套方案", plans.size());
        return plans;
    }

    private ItineraryPlanVO generateBudgetPlan(ItineraryGenerateDTO dto, List<ScenicSpot> scenicSpots,
            List<Hotel> hotels, List<HotelRoom> hotelRooms,
            List<Transportation> departTransport, List<Transportation> returnTransport,
            List<GuideInfo> guides) {

        ItineraryPlanVO plan = initPlanVO(dto, "经济实惠型");

        List<ScenicSpot> selectedScenics = selectScenics(scenicSpots, dto.getPreferences(), dto.getTravelDays(), "BUDGET");
        HotelRoom selectedRoom = selectHotelRoom(hotels, hotelRooms, dto.getPeopleCount(), "BUDGET");
        Transportation selectedDepartTransport = selectTransport(departTransport, dto.getTransportType(), "BUDGET");
        Transportation selectedReturnTransport = selectTransport(returnTransport, dto.getTransportType(), "BUDGET");
        GuideInfo selectedGuide = selectGuide(guides, selectedScenics, dto.getNeedGuide());

        calculateAndSetPrices(plan, selectedScenics, selectedRoom, selectedDepartTransport,
                selectedReturnTransport, selectedGuide, dto);

        plan.setDays(generateDayPlans(selectedScenics, selectedRoom, dto));

        if (selectedGuide != null) {
            plan.setGuide(convertToGuideVO(selectedGuide, dto.getTravelDays()));
        }

        if (selectedDepartTransport != null) {
            plan.setDepartureTransport(convertToTransportVO(selectedDepartTransport, dto.getPeopleCount(), true, false));
        }
        if (selectedReturnTransport != null) {
            plan.setReturnTransport(convertToTransportVO(selectedReturnTransport, dto.getPeopleCount(), false, true));
        }

        plan.setMatchScore(calculateMatchScore(plan, dto, selectedScenics, selectedRoom, selectedGuide));

        return plan;
    }

    private ItineraryPlanVO generateComfortPlan(ItineraryGenerateDTO dto, List<ScenicSpot> scenicSpots,
            List<Hotel> hotels, List<HotelRoom> hotelRooms,
            List<Transportation> departTransport, List<Transportation> returnTransport,
            List<GuideInfo> guides) {

        ItineraryPlanVO plan = initPlanVO(dto, "舒适品质型");

        List<ScenicSpot> selectedScenics = selectScenics(scenicSpots, dto.getPreferences(), dto.getTravelDays(), "COMFORT");
        HotelRoom selectedRoom = selectHotelRoom(hotels, hotelRooms, dto.getPeopleCount(), "COMFORT");
        Transportation selectedDepartTransport = selectTransport(departTransport, dto.getTransportType(), "COMFORT");
        Transportation selectedReturnTransport = selectTransport(returnTransport, dto.getTransportType(), "COMFORT");
        GuideInfo selectedGuide = selectGuide(guides, selectedScenics, true);

        calculateAndSetPrices(plan, selectedScenics, selectedRoom, selectedDepartTransport,
                selectedReturnTransport, selectedGuide, dto);

        plan.setDays(generateDayPlans(selectedScenics, selectedRoom, dto));

        if (selectedGuide != null) {
            plan.setGuide(convertToGuideVO(selectedGuide, dto.getTravelDays()));
        }
        if (selectedDepartTransport != null) {
            plan.setDepartureTransport(convertToTransportVO(selectedDepartTransport, dto.getPeopleCount(), true, false));
        }
        if (selectedReturnTransport != null) {
            plan.setReturnTransport(convertToTransportVO(selectedReturnTransport, dto.getPeopleCount(), false, true));
        }

        plan.setMatchScore(calculateMatchScore(plan, dto, selectedScenics, selectedRoom, selectedGuide));

        return plan;
    }

    private ItineraryPlanVO generatePremiumPlan(ItineraryGenerateDTO dto, List<ScenicSpot> scenicSpots,
            List<Hotel> hotels, List<HotelRoom> hotelRooms,
            List<Transportation> departTransport, List<Transportation> returnTransport,
            List<GuideInfo> guides) {

        ItineraryPlanVO plan = initPlanVO(dto, "尊享豪华型");

        List<ScenicSpot> selectedScenics = selectScenics(scenicSpots, dto.getPreferences(), dto.getTravelDays(), "PREMIUM");
        HotelRoom selectedRoom = selectHotelRoom(hotels, hotelRooms, dto.getPeopleCount(), "PREMIUM");
        Transportation selectedDepartTransport = selectTransport(departTransport, dto.getTransportType(), "PREMIUM");
        Transportation selectedReturnTransport = selectTransport(returnTransport, dto.getTransportType(), "PREMIUM");
        GuideInfo selectedGuide = selectBestGuide(guides, selectedScenics);

        calculateAndSetPrices(plan, selectedScenics, selectedRoom, selectedDepartTransport,
                selectedReturnTransport, selectedGuide, dto);

        plan.setDays(generateDayPlans(selectedScenics, selectedRoom, dto));

        if (selectedGuide != null) {
            plan.setGuide(convertToGuideVO(selectedGuide, dto.getTravelDays()));
        }
        if (selectedDepartTransport != null) {
            plan.setDepartureTransport(convertToTransportVO(selectedDepartTransport, dto.getPeopleCount(), true, false));
        }
        if (selectedReturnTransport != null) {
            plan.setReturnTransport(convertToTransportVO(selectedReturnTransport, dto.getPeopleCount(), false, true));
        }

        plan.setMatchScore(calculateMatchScore(plan, dto, selectedScenics, selectedRoom, selectedGuide));

        return plan;
    }

    private ItineraryPlanVO initPlanVO(ItineraryGenerateDTO dto, String planType) {
        ItineraryPlanVO plan = new ItineraryPlanVO();
        plan.setDestination(dto.getDestination());
        plan.setDepartureCity(dto.getDepartureCity());
        plan.setPeopleCount(dto.getPeopleCount());
        plan.setBudget(dto.getBudget());
        plan.setTravelDays(dto.getTravelDays());
        if (StrUtil.isNotBlank(dto.getStartDate())) {
            plan.setStartDate(LocalDate.parse(dto.getStartDate()));
        }
        if (StrUtil.isNotBlank(dto.getEndDate())) {
            plan.setEndDate(LocalDate.parse(dto.getEndDate()));
        }
        plan.setStatus("DRAFT");
        return plan;
    }

    private List<ScenicSpot> getScenicSpotsByCity(String city) {
        LambdaQueryWrapper<ScenicSpot> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScenicSpot::getCity, city)
                .eq(ScenicSpot::getStatus, 1)
                .orderByDesc(ScenicSpot::getPopularity, ScenicSpot::getRating);
        return scenicSpotMapper.selectList(wrapper);
    }

    private List<Hotel> getHotelsByCity(String city) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getCity, city)
                .eq(Hotel::getStatus, 1)
                .orderByDesc(Hotel::getRating);
        return hotelMapper.selectList(wrapper);
    }

    private List<HotelRoom> getHotelRoomsByHotelIds(List<Long> hotelIds) {
        LambdaQueryWrapper<HotelRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(HotelRoom::getHotelId, hotelIds)
                .eq(HotelRoom::getStatus, 1)
                .gt(HotelRoom::getAvailableRooms, 0)
                .orderByAsc(HotelRoom::getPricePerNight);
        return hotelRoomMapper.selectList(wrapper);
    }

    private List<Transportation> getTransportations(String from, String to, String date) {
        LocalDate localDate = date != null ? LocalDate.parse(date) : LocalDate.now().plusDays(7);
        LocalDateTime startOfDay = localDate.atStartOfDay();
        LocalDateTime endOfDay = localDate.atTime(23, 59, 59);

        LambdaQueryWrapper<Transportation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Transportation::getDepartureCity, from)
                .eq(Transportation::getArrivalCity, to)
                .eq(Transportation::getStatus, 1)
                .gt(Transportation::getAvailableSeats, 0)
                .between(Transportation::getDepartureTime, startOfDay, endOfDay)
                .orderByAsc(Transportation::getPrice);
        return transportationMapper.selectList(wrapper);
    }

    private List<GuideInfo> getAvailableGuides() {
        LambdaQueryWrapper<GuideInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideInfo::getStatus, 1)
                .apply("current_load < max_load")
                .orderByDesc(GuideInfo::getRating, GuideInfo::getExperience);
        return guideInfoMapper.selectList(wrapper);
    }

    private List<ScenicSpot> selectScenics(List<ScenicSpot> allScenics, List<String> preferences,
            int days, String level) {
        if (CollUtil.isEmpty(allScenics)) {
            return Collections.emptyList();
        }

        int scenicCount = days * 2;
        List<ScenicSpot> sorted = new ArrayList<>(allScenics);

        if (CollUtil.isNotEmpty(preferences)) {
            sorted.sort((a, b) -> {
                int scoreA = calculatePreferenceScore(a, preferences);
                int scoreB = calculatePreferenceScore(b, preferences);
                return Integer.compare(scoreB, scoreA);
            });
        }

        switch (level) {
            case "BUDGET":
                return sorted.stream()
                        .sorted(Comparator.comparing(ScenicSpot::getTicketPrice)
                                .thenComparing(ScenicSpot::getPopularity).reversed())
                        .limit(scenicCount)
                        .collect(Collectors.toList());
            case "COMFORT":
                return sorted.stream()
                        .sorted(Comparator.comparing(ScenicSpot::getPopularity).reversed()
                                .thenComparing(ScenicSpot::getRating).reversed())
                        .limit(scenicCount + 1)
                        .collect(Collectors.toList());
            case "PREMIUM":
                return sorted.stream()
                        .sorted(Comparator.comparing(ScenicSpot::getRating).reversed()
                                .thenComparing(ScenicSpot::getLevel).reversed())
                        .limit(scenicCount + 2)
                        .collect(Collectors.toList());
            default:
                return sorted.subList(0, Math.min(scenicCount, sorted.size()));
        }
    }

    private int calculatePreferenceScore(ScenicSpot spot, List<String> preferences) {
        int score = 0;
        String tags = spot.getTags() != null ? spot.getTags() : "";
        String category = spot.getCategory() != null ? spot.getCategory() : "";

        for (String pref : preferences) {
            if (tags.contains(pref) || category.contains(pref)) {
                score += 10;
            }
        }
        return score;
    }

    private HotelRoom selectHotelRoom(List<Hotel> hotels, List<HotelRoom> rooms,
            int peopleCount, String level) {
        if (CollUtil.isEmpty(rooms)) {
            return null;
        }

        Map<Long, Hotel> hotelMap = hotels.stream()
                .collect(Collectors.toMap(Hotel::getId, h -> h));

        List<HotelRoom> suitableRooms = rooms.stream()
                .filter(room -> room.getMaxGuests() >= peopleCount || room.getMaxGuests() * 2 >= peopleCount)
                .filter(room -> hotelMap.containsKey(room.getHotelId()))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(suitableRooms)) {
            return rooms.get(0);
        }

        switch (level) {
            case "BUDGET":
                return suitableRooms.stream()
                        .sorted(Comparator.comparing(HotelRoom::getPricePerNight))
                        .findFirst().orElse(suitableRooms.get(0));
            case "COMFORT":
                return suitableRooms.stream()
                        .sorted((a, b) -> {
                            Hotel hotelA = hotelMap.get(a.getHotelId());
                            Hotel hotelB = hotelMap.get(b.getHotelId());
                            int ratingCompare = hotelB.getRating().compareTo(hotelA.getRating());
                            if (ratingCompare != 0) return ratingCompare;
                            return a.getPricePerNight().compareTo(b.getPricePerNight());
                        })
                        .skip(suitableRooms.size() / 3)
                        .findFirst().orElse(suitableRooms.get(suitableRooms.size() / 2));
            case "PREMIUM":
                return suitableRooms.stream()
                        .sorted((a, b) -> {
                            Hotel hotelA = hotelMap.get(a.getHotelId());
                            Hotel hotelB = hotelMap.get(b.getHotelId());
                            int starCompare = Integer.compare(
                                    hotelB.getStarLevel() != null ? hotelB.getStarLevel() : 0,
                                    hotelA.getStarLevel() != null ? hotelA.getStarLevel() : 0);
                            if (starCompare != 0) return starCompare;
                            return b.getPricePerNight().compareTo(a.getPricePerNight());
                        })
                        .findFirst().orElse(suitableRooms.get(suitableRooms.size() - 1));
            default:
                return suitableRooms.get(0);
        }
    }

    private Transportation selectTransport(List<Transportation> transportations,
            String preferredType, String level) {
        if (CollUtil.isEmpty(transportations)) {
            return null;
        }

        List<Transportation> filtered = new ArrayList<>(transportations);
        if (StrUtil.isNotBlank(preferredType)) {
            filtered = transportations.stream()
                    .filter(t -> t.getType().equalsIgnoreCase(preferredType))
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(filtered)) {
                filtered = new ArrayList<>(transportations);
            }
        }

        switch (level) {
            case "BUDGET":
                return filtered.stream()
                        .sorted(Comparator.comparing(Transportation::getPrice))
                        .findFirst().orElse(null);
            case "COMFORT":
                return filtered.stream()
                        .sorted(Comparator.comparing(Transportation::getDurationMinutes)
                                .thenComparing(Transportation::getPrice))
                        .findFirst().orElse(null);
            case "PREMIUM":
                return filtered.stream()
                        .sorted(Comparator.comparing(Transportation::getDepartureTime))
                        .skip(filtered.size() / 2)
                        .findFirst().orElse(null);
            default:
                return filtered.get(0);
        }
    }

    private GuideInfo selectGuide(List<GuideInfo> guides, List<ScenicSpot> scenics, Boolean needGuide) {
        if (CollUtil.isEmpty(guides) || (needGuide != null && !needGuide)) {
            return null;
        }
        return guides.get(0);
    }

    private GuideInfo selectBestGuide(List<GuideInfo> guides, List<ScenicSpot> scenics) {
        if (CollUtil.isEmpty(guides)) {
            return null;
        }
        return guides.stream()
                .sorted(Comparator.comparing(GuideInfo::getRating).reversed()
                        .thenComparing(GuideInfo::getExperience).reversed())
                .findFirst().orElse(null);
    }

    private void calculateAndSetPrices(ItineraryPlanVO plan, List<ScenicSpot> scenics,
            HotelRoom room, Transportation departTransport, Transportation returnTransport,
            GuideInfo guide, ItineraryGenerateDTO dto) {

        int people = dto.getPeopleCount();
        int days = dto.getTravelDays();

        BigDecimal scenicTotal = scenics.stream()
                .map(s -> s.getTicketPrice().multiply(BigDecimal.valueOf(people)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        plan.setScenicTotalPrice(scenicTotal);

        BigDecimal hotelTotal = BigDecimal.ZERO;
        if (room != null) {
            int roomCount = (int) Math.ceil((double) people / room.getMaxGuests());
            hotelTotal = room.getPricePerNight()
                    .multiply(BigDecimal.valueOf(roomCount))
                    .multiply(BigDecimal.valueOf(days - 1));
        }
        plan.setHotelTotalPrice(hotelTotal);

        BigDecimal transportTotal = BigDecimal.ZERO;
        if (departTransport != null) {
            transportTotal = transportTotal.add(
                    departTransport.getPrice().multiply(BigDecimal.valueOf(people)));
        }
        if (returnTransport != null) {
            transportTotal = transportTotal.add(
                    returnTransport.getPrice().multiply(BigDecimal.valueOf(people)));
        }
        plan.setTransportTotalPrice(transportTotal);

        BigDecimal guideTotal = BigDecimal.ZERO;
        if (guide != null) {
            guideTotal = GUIDE_DAILY_FEE.multiply(BigDecimal.valueOf(days));
        }
        plan.setGuideTotalPrice(guideTotal);

        BigDecimal subtotal = scenicTotal.add(hotelTotal).add(transportTotal).add(guideTotal);
        BigDecimal otherFee = subtotal.multiply(OTHER_FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        plan.setOtherFee(otherFee);

        BigDecimal total = subtotal.add(otherFee).setScale(2, RoundingMode.HALF_UP);
        plan.setTotalPrice(total);
    }

    private List<ItineraryDayVO> generateDayPlans(List<ScenicSpot> scenics,
            HotelRoom room, ItineraryGenerateDTO dto) {
        List<ItineraryDayVO> days = new ArrayList<>();
        int totalDays = dto.getTravelDays();

        List<ScenicSpot> sortedScenics = new ArrayList<>(scenics);
        sortedScenics.sort(Comparator.comparing(ScenicSpot::getPlayHours).reversed());

        int scenicsPerDay = (int) Math.ceil((double) sortedScenics.size() / totalDays);
        int scenicIndex = 0;

        LocalDate startDate = dto.getStartDate() != null 
                ? LocalDate.parse(dto.getStartDate()) 
                : LocalDate.now().plusDays(7);

        for (int i = 0; i < totalDays; i++) {
            ItineraryDayVO day = new ItineraryDayVO();
            day.setDayNum(i + 1);
            day.setDate(startDate.plusDays(i));

            int dayScenicCount = Math.min(scenicsPerDay, sortedScenics.size() - scenicIndex);
            List<ScenicSpot> dayScenics = new ArrayList<>();
            for (int j = 0; j < dayScenicCount && scenicIndex < sortedScenics.size(); j++) {
                dayScenics.add(sortedScenics.get(scenicIndex++));
            }

            day.setTitle("第" + (i + 1) + "天 - " + (dayScenics.isEmpty() ? "自由活动" :
                    dayScenics.get(0).getName() + (dayScenics.size() > 1 ? "等" : "")));

            StringBuilder morningDesc = new StringBuilder("上午：");
            StringBuilder afternoonDesc = new StringBuilder("下午：");
            StringBuilder eveningDesc = new StringBuilder("晚上：自由活动，体验当地美食");

            List<ScenicSpotVO> scenicVOS = new ArrayList<>();

            for (int j = 0; j < dayScenics.size(); j++) {
                ScenicSpot scenic = dayScenics.get(j);
                ScenicSpotVO vo = BeanUtil.copyProperties(scenic, ScenicSpotVO.class);
                vo.setSubtotal(scenic.getTicketPrice().multiply(BigDecimal.valueOf(dto.getPeopleCount())));
                vo.setDurationMinutes(scenic.getPlayHours() != null ?
                        (int) (scenic.getPlayHours().doubleValue() * 60) : 120);

                if (j < (dayScenicCount + 1) / 2) {
                    morningDesc.append(scenic.getName()).append("、");
                    vo.setTimePeriod("MORNING");
                } else {
                    afternoonDesc.append(scenic.getName()).append("、");
                    vo.setTimePeriod("AFTERNOON");
                }

                scenicVOS.add(vo);
            }

            if (morningDesc.toString().endsWith("、")) {
                morningDesc.deleteCharAt(morningDesc.length() - 1);
            } else if (morningDesc.toString().equals("上午：")) {
                morningDesc.append("自由活动");
            }
            if (afternoonDesc.toString().endsWith("、")) {
                afternoonDesc.deleteCharAt(afternoonDesc.length() - 1);
            } else if (afternoonDesc.toString().equals("下午：")) {
                afternoonDesc.append("自由活动");
            }

            day.setMorningActivity(morningDesc.toString());
            day.setAfternoonActivity(afternoonDesc.toString());
            day.setEveningActivity(eveningDesc.toString());
            day.setScenics(scenicVOS);

            if (i < totalDays - 1 && room != null) {
                day.setHotelId(room.getHotelId());
                day.setHotelRoomId(room.getId());
                day.setRoomType(room.getRoomType());
                day.setHotelPrice(room.getPricePerNight());
                day.setBreakfastIncluded(room.getBreakfastIncluded());
            }

            if (i == 0) {
                day.setLunchIncluded(0);
                day.setDinnerIncluded(0);
            }

            days.add(day);
        }

        return days;
    }

    private BigDecimal calculateMatchScore(ItineraryPlanVO plan, ItineraryGenerateDTO dto,
            List<ScenicSpot> scenics, HotelRoom room, GuideInfo guide) {

        double score = 100.0;

        if (dto.getBudget() != null && dto.getBudget().compareTo(BigDecimal.ZERO) > 0) {
            double budgetRatio = plan.getTotalPrice().doubleValue() / dto.getBudget().doubleValue();
            if (budgetRatio <= 1.0) {
                score += (1.0 - budgetRatio) * 10;
            } else {
                score -= (budgetRatio - 1.0) * 30;
            }
        }

        if (CollUtil.isNotEmpty(dto.getPreferences())) {
            int matchCount = 0;
            for (ScenicSpot scenic : scenics) {
                for (String pref : dto.getPreferences()) {
                    if ((scenic.getTags() != null && scenic.getTags().contains(pref)) ||
                            (scenic.getCategory() != null && scenic.getCategory().contains(pref))) {
                        matchCount++;
                        break;
                    }
                }
            }
            double prefRatio = (double) matchCount / scenics.size();
            score += prefRatio * 10;
        }

        if (room != null) {
            String level = dto.getHotelLevel();
            if (StrUtil.isNotBlank(level)) {
                try {
                    int expectedLevel = Integer.parseInt(level.replace("星", "").replace("星级", ""));
                    if (room.getMaxGuests() != null) {
                        Hotel hotel = hotelMapper.selectById(room.getHotelId());
                        if (hotel != null && hotel.getStarLevel() != null) {
                            if (hotel.getStarLevel() >= expectedLevel) {
                                score += 5;
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        if (guide != null) {
            score += guide.getRating() != null ? guide.getRating().doubleValue() : 4.0;
            if (guide.getCurrentLoad() != null && guide.getMaxLoad() != null && guide.getMaxLoad() > 0) {
                double loadRatio = (double) guide.getCurrentLoad() / guide.getMaxLoad();
                score += (1.0 - loadRatio) * 5;
            }
        }

        score = Math.max(0, Math.min(100, score));
        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }

    private GuideInfoVO convertToGuideVO(GuideInfo guide, int days) {
        GuideInfoVO vo = BeanUtil.copyProperties(guide, GuideInfoVO.class);
        vo.setServiceFee(GUIDE_DAILY_FEE.multiply(BigDecimal.valueOf(days)));
        vo.setServiceDays(days);

        if (guide.getAgencyId() != null) {
            AgencyInfo agency = agencyInfoMapper.selectById(guide.getAgencyId());
            if (agency != null) {
                vo.setAgencyName(agency.getAgencyName());
            }
        }

        SysUser user = sysUserMapper.selectById(guide.getUserId());
        if (user != null) {
            vo.setRealName(user.getRealName());
            vo.setAvatar(user.getAvatar());
        }

        return vo;
    }

    private TransportVO convertToTransportVO(Transportation transport, int peopleCount,
            boolean isDeparture, boolean isReturn) {
        TransportVO vo = BeanUtil.copyProperties(transport, TransportVO.class);
        vo.setIsDeparture(isDeparture ? 1 : 0);
        vo.setIsReturn(isReturn ? 1 : 0);
        vo.setSubtotal(transport.getPrice().multiply(BigDecimal.valueOf(peopleCount)));
        return vo;
    }

    @Override
    public ItineraryPlanVO getPlanDetail(Long planId) {
        ItineraryPlan plan = itineraryPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(ResultCode.PLAN_NOT_EXIST);
        }
        return buildPlanDetailVO(plan);
    }

    private ItineraryPlanVO buildPlanDetailVO(ItineraryPlan plan) {
        ItineraryPlanVO vo = BeanUtil.copyProperties(plan, ItineraryPlanVO.class);

        LambdaQueryWrapper<ItineraryDay> dayWrapper = new LambdaQueryWrapper<>();
        dayWrapper.eq(ItineraryDay::getPlanId, plan.getId())
                .orderByAsc(ItineraryDay::getDayNum);
        List<ItineraryDay> days = itineraryDayMapper.selectList(dayWrapper);

        List<ItineraryDayVO> dayVOS = new ArrayList<>();
        for (ItineraryDay day : days) {
            ItineraryDayVO dayVO = BeanUtil.copyProperties(day, ItineraryDayVO.class);

            if (day.getHotelId() != null) {
                Hotel hotel = hotelMapper.selectById(day.getHotelId());
                if (hotel != null) {
                    dayVO.setHotelName(hotel.getName());
                }
            }

            LambdaQueryWrapper<ItineraryScenic> scenicWrapper = new LambdaQueryWrapper<>();
            scenicWrapper.eq(ItineraryScenic::getDayId, day.getId())
                    .orderByAsc(ItineraryScenic::getSortOrder);
            List<ItineraryScenic> scenics = itineraryScenicMapper.selectList(scenicWrapper);

            List<ScenicSpotVO> scenicVOS = new ArrayList<>();
            for (ItineraryScenic is : scenics) {
                ScenicSpot spot = scenicSpotMapper.selectById(is.getScenicId());
                if (spot != null) {
                    ScenicSpotVO spotVO = BeanUtil.copyProperties(spot, ScenicSpotVO.class);
                    spotVO.setTimePeriod(is.getTimePeriod());
                    spotVO.setDurationMinutes(is.getDurationMinutes());
                    spotVO.setSubtotal(is.getSubtotal());
                    scenicVOS.add(spotVO);
                }
            }
            dayVO.setScenics(scenicVOS);
            dayVOS.add(dayVO);
        }
        vo.setDays(dayVOS);

        LambdaQueryWrapper<ItineraryGuide> guideWrapper = new LambdaQueryWrapper<>();
        guideWrapper.eq(ItineraryGuide::getPlanId, plan.getId());
        ItineraryGuide itineraryGuide = itineraryGuideMapper.selectOne(guideWrapper);
        if (itineraryGuide != null) {
            GuideInfo guide = guideInfoMapper.selectById(itineraryGuide.getGuideId());
            if (guide != null) {
                GuideInfoVO guideVO = convertToGuideVO(guide, plan.getTravelDays());
                guideVO.setStatus(itineraryGuide.getStatus());
                vo.setGuide(guideVO);
            }
        }

        LambdaQueryWrapper<ItineraryTransport> transportWrapper = new LambdaQueryWrapper<>();
        transportWrapper.eq(ItineraryTransport::getPlanId, plan.getId());
        List<ItineraryTransport> transports = itineraryTransportMapper.selectList(transportWrapper);
        for (ItineraryTransport it : transports) {
            Transportation transport = transportationMapper.selectById(it.getTransportId());
            if (transport != null) {
                TransportVO transportVO = convertToTransportVO(transport,
                        plan.getPeopleCount(), it.getIsDeparture() == 1, it.getIsReturn() == 1);
                if (it.getIsDeparture() == 1) {
                    vo.setDepartureTransport(transportVO);
                }
                if (it.getIsReturn() == 1) {
                    vo.setReturnTransport(transportVO);
                }
            }
        }

        return vo;
    }

    @Override
    public List<ItineraryPlanVO> getMyPlans() {
        Long userId = userContext.getCurrentUserId();
        if (userId == null) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<ItineraryPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItineraryPlan::getTouristId, userId)
                .orderByDesc(ItineraryPlan::getCreateTime);
        List<ItineraryPlan> plans = itineraryPlanMapper.selectList(wrapper);

        return plans.stream()
                .map(plan -> {
                    ItineraryPlanVO vo = BeanUtil.copyProperties(plan, ItineraryPlanVO.class);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItineraryPlanVO savePlan(ItineraryGenerateDTO dto) {
        Long userId = userContext.getCurrentUserId();

        List<ItineraryPlanVO> generatedPlans = generateItinerary(dto);
        if (CollUtil.isEmpty(generatedPlans)) {
            throw new BusinessException("生成行程方案失败");
        }

        ItineraryPlanVO bestPlan = generatedPlans.get(0);

        String planNo = "PLAN" + System.currentTimeMillis() + IdUtil.randomUUID().substring(0, 4).toUpperCase();

        ItineraryPlan plan = new ItineraryPlan();
        plan.setPlanNo(planNo);
        plan.setTouristId(userId);
        plan.setDestination(bestPlan.getDestination());
        plan.setDepartureCity(bestPlan.getDepartureCity());
        plan.setPeopleCount(bestPlan.getPeopleCount());
        plan.setBudget(bestPlan.getBudget());
        plan.setTravelDays(bestPlan.getTravelDays());
        plan.setStartDate(bestPlan.getStartDate());
        plan.setEndDate(bestPlan.getEndDate());
        plan.setTotalPrice(bestPlan.getTotalPrice());
        plan.setHotelTotalPrice(bestPlan.getHotelTotalPrice());
        plan.setScenicTotalPrice(bestPlan.getScenicTotalPrice());
        plan.setTransportTotalPrice(bestPlan.getTransportTotalPrice());
        plan.setGuideTotalPrice(bestPlan.getGuideTotalPrice());
        plan.setOtherFee(bestPlan.getOtherFee());
        plan.setStatus("DRAFT");
        plan.setMatchScore(bestPlan.getMatchScore());
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        itineraryPlanMapper.insert(plan);

        int dayNum = 1;
        for (ItineraryDayVO dayVO : bestPlan.getDays()) {
            ItineraryDay day = new ItineraryDay();
            day.setPlanId(plan.getId());
            day.setDayNum(dayNum++);
            day.setDate(dayVO.getDate());
            day.setTitle(dayVO.getTitle());
            day.setDescription(dayVO.getDescription());
            day.setMorningActivity(dayVO.getMorningActivity());
            day.setAfternoonActivity(dayVO.getAfternoonActivity());
            day.setEveningActivity(dayVO.getEveningActivity());
            day.setBreakfastIncluded(dayVO.getBreakfastIncluded());
            day.setLunchIncluded(dayVO.getLunchIncluded());
            day.setDinnerIncluded(dayVO.getDinnerIncluded());
            day.setHotelId(dayVO.getHotelId());
            day.setHotelRoomId(dayVO.getHotelRoomId());
            day.setHotelPrice(dayVO.getHotelPrice());
            day.setSortOrder(dayNum);
            day.setCreateTime(LocalDateTime.now());
            itineraryDayMapper.insert(day);

            if (CollUtil.isNotEmpty(dayVO.getScenics())) {
                int sortOrder = 1;
                for (ScenicSpotVO scenicVO : dayVO.getScenics()) {
                    ItineraryScenic is = new ItineraryScenic();
                    is.setPlanId(plan.getId());
                    is.setDayId(day.getId());
                    is.setScenicId(scenicVO.getId());
                    is.setScenicName(scenicVO.getName());
                    is.setDurationMinutes(scenicVO.getDurationMinutes());
                    is.setTicketPrice(scenicVO.getTicketPrice());
                    is.setQuantity(dto.getPeopleCount());
                    is.setSubtotal(scenicVO.getSubtotal());
                    is.setTimePeriod(scenicVO.getTimePeriod());
                    is.setSortOrder(sortOrder++);
                    is.setCreateTime(LocalDateTime.now());
                    itineraryScenicMapper.insert(is);
                }
            }
        }

        if (bestPlan.getDepartureTransport() != null) {
            ItineraryTransport it = new ItineraryTransport();
            it.setPlanId(plan.getId());
            it.setTransportId(bestPlan.getDepartureTransport().getId());
            it.setTransportType(bestPlan.getDepartureTransport().getType());
            it.setTransportNo(bestPlan.getDepartureTransport().getTransportNo());
            it.setIsDeparture(1);
            it.setIsReturn(0);
            it.setTicketPrice(bestPlan.getDepartureTransport().getPrice());
            it.setQuantity(dto.getPeopleCount());
            it.setSubtotal(bestPlan.getDepartureTransport().getSubtotal());
            it.setCreateTime(LocalDateTime.now());
            itineraryTransportMapper.insert(it);
        }

        if (bestPlan.getReturnTransport() != null) {
            ItineraryTransport it = new ItineraryTransport();
            it.setPlanId(plan.getId());
            it.setTransportId(bestPlan.getReturnTransport().getId());
            it.setTransportType(bestPlan.getReturnTransport().getType());
            it.setTransportNo(bestPlan.getReturnTransport().getTransportNo());
            it.setIsDeparture(0);
            it.setIsReturn(1);
            it.setTicketPrice(bestPlan.getReturnTransport().getPrice());
            it.setQuantity(dto.getPeopleCount());
            it.setSubtotal(bestPlan.getReturnTransport().getSubtotal());
            it.setCreateTime(LocalDateTime.now());
            itineraryTransportMapper.insert(it);
        }

        if (bestPlan.getGuide() != null) {
            ItineraryGuide ig = new ItineraryGuide();
            ig.setPlanId(plan.getId());
            ig.setGuideId(bestPlan.getGuide().getId());
            ig.setGuideName(bestPlan.getGuide().getRealName());
            ig.setServiceFee(bestPlan.getGuide().getServiceFee());
            ig.setServiceDays(bestPlan.getGuide().getServiceDays());
            ig.setStatus("PENDING");
            ig.setCreateTime(LocalDateTime.now());
            itineraryGuideMapper.insert(ig);
        }

        bestPlan.setId(plan.getId());
        bestPlan.setPlanNo(planNo);
        return bestPlan;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPlan(Long planId) {
        ItineraryPlan plan = itineraryPlanMapper.selectById(planId);
        if (plan == null) {
            throw new BusinessException(ResultCode.PLAN_NOT_EXIST);
        }

        if (!"DRAFT".equals(plan.getStatus())) {
            throw new BusinessException(ResultCode.PLAN_STATUS_ERROR);
        }

        plan.setStatus("CONFIRMED");
        plan.setUpdateTime(LocalDateTime.now());
        itineraryPlanMapper.updateById(plan);
    }
}

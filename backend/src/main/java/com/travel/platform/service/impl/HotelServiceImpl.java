package com.travel.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.platform.entity.Hotel;
import com.travel.platform.entity.HotelRoom;
import com.travel.platform.mapper.HotelMapper;
import com.travel.platform.mapper.HotelRoomMapper;
import com.travel.platform.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelMapper hotelMapper;
    private final HotelRoomMapper hotelRoomMapper;

    @Override
    public IPage<Hotel> list(String city, Integer starLevel, String category, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getStatus, 1);
        if (StrUtil.isNotBlank(city)) {
            wrapper.eq(Hotel::getCity, city);
        }
        if (starLevel != null) {
            wrapper.eq(Hotel::getStarLevel, starLevel);
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Hotel::getCategory, category);
        }
        wrapper.orderByDesc(Hotel::getRating, Hotel::getReviewCount);
        Page<Hotel> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        return hotelMapper.selectPage(page, wrapper);
    }

    @Override
    public Hotel getById(Long id) {
        return hotelMapper.selectById(id);
    }

    @Override
    public List<HotelRoom> getRooms(Long hotelId) {
        LambdaQueryWrapper<HotelRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HotelRoom::getHotelId, hotelId)
                .eq(HotelRoom::getStatus, 1)
                .orderByAsc(HotelRoom::getPricePerNight);
        return hotelRoomMapper.selectList(wrapper);
    }
}

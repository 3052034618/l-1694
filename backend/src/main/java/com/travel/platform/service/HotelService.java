package com.travel.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.entity.Hotel;
import com.travel.platform.entity.HotelRoom;

import java.util.List;

public interface HotelService {

    IPage<Hotel> list(String city, Integer starLevel, String category, Integer pageNum, Integer pageSize);

    Hotel getById(Long id);

    List<HotelRoom> getRooms(Long hotelId);
}

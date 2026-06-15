package com.travel.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.travel.platform.common.Result;
import com.travel.platform.entity.Hotel;
import com.travel.platform.entity.HotelRoom;
import com.travel.platform.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @GetMapping
    public Result<IPage<Hotel>> list(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer starLevel,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        IPage<Hotel> page = hotelService.list(city, starLevel, category, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Hotel> getById(@PathVariable Long id) {
        Hotel hotel = hotelService.getById(id);
        return Result.success(hotel);
    }

    @GetMapping("/{id}/rooms")
    public Result<List<HotelRoom>> getRooms(@PathVariable Long id) {
        List<HotelRoom> rooms = hotelService.getRooms(id);
        return Result.success(rooms);
    }
}

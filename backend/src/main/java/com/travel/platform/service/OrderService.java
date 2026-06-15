package com.travel.platform.service;

import com.travel.platform.entity.TravelOrder;

import java.util.List;

public interface OrderService {

    TravelOrder createOrder(Long planId);

    List<TravelOrder> getOrderList(String status, Integer pageNum, Integer pageSize);

    TravelOrder getOrderDetail(Long orderId);

    TravelOrder payOrder(Long orderId, String payMethod);

    void confirmOrder(Long orderId);

    void cancelOrder(Long orderId);

    void completeOrder(Long orderId);
}

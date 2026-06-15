package com.travel.platform.controller;

import com.travel.platform.common.Result;
import com.travel.platform.entity.TravelOrder;
import com.travel.platform.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<TravelOrder> createOrder(@RequestParam Long planId) {
        TravelOrder order = orderService.createOrder(planId);
        return Result.success("订单创建成功", order);
    }

    @GetMapping
    public Result<List<TravelOrder>> getOrderList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        List<TravelOrder> orders = orderService.getOrderList(status, pageNum, pageSize);
        return Result.success(orders);
    }

    @GetMapping("/{id}")
    public Result<TravelOrder> getOrderDetail(@PathVariable Long id) {
        TravelOrder order = orderService.getOrderDetail(id);
        return Result.success(order);
    }

    @PostMapping("/{id}/pay")
    public Result<TravelOrder> payOrder(@PathVariable Long id, @RequestParam String payMethod) {
        TravelOrder order = orderService.payOrder(id, payMethod);
        return Result.success("支付成功", order);
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirmOrder(@PathVariable Long id) {
        orderService.confirmOrder(id);
        return Result.success("订单确认成功", null);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success("订单取消成功", null);
    }

    @PostMapping("/{id}/complete")
    public Result<Void> completeOrder(@PathVariable Long id) {
        orderService.completeOrder(id);
        return Result.success("订单完成", null);
    }
}

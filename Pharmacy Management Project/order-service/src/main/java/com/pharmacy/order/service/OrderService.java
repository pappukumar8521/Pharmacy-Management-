package com.pharmacy.order.service;

import com.pharmacy.order.dto.OrderDto;
import com.pharmacy.order.dto.OrderResponseDto;

import java.util.List;

public interface OrderService {
    OrderResponseDto placeOrder(OrderDto orderDto);
    OrderResponseDto verifyOrder(Long id);
    OrderResponseDto markAsPickedUp(Long id);
    List<OrderResponseDto> getAllOrders();
}

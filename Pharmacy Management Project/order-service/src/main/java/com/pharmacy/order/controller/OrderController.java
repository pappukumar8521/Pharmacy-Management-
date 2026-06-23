package com.pharmacy.order.controller;

import com.pharmacy.order.dto.OrderDto;
import com.pharmacy.order.dto.OrderResponseDto;
import com.pharmacy.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> placeOrder(@RequestBody OrderDto orderDto) {
        OrderResponseDto response = orderService.placeOrder(orderDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<OrderResponseDto> verifyOrder(@PathVariable Long id) {
        OrderResponseDto response = orderService.verifyOrder(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/pickup")
    public ResponseEntity<OrderResponseDto> markAsPickedUp(@PathVariable Long id) {
        OrderResponseDto response = orderService.markAsPickedUp(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        List<OrderResponseDto> responses = orderService.getAllOrders();
        return ResponseEntity.ok(responses);
    }
}

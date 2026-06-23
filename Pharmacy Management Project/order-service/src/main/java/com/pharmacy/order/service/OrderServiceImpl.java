package com.pharmacy.order.service;

import com.pharmacy.order.client.SupplierClient;
import com.pharmacy.order.client.UserClient;
import com.pharmacy.order.dto.OrderDto;
import com.pharmacy.order.dto.OrderItemDto;
import com.pharmacy.order.dto.OrderResponseDto;
import com.pharmacy.order.entity.Order;
import com.pharmacy.order.entity.OrderItem;
import com.pharmacy.order.entity.OrderStatus;
import com.pharmacy.order.exception.ResourceNotFoundException;
import com.pharmacy.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final SupplierClient supplierClient;

    @Override
    @Transactional
    public OrderResponseDto placeOrder(OrderDto orderDto) {
        // 1. Validate User (Doctor)
        try {
            userClient.getUserById(orderDto.getDoctorId());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid Doctor ID or User Service unavailable.");
        }

        // 2. Validate Drug Availability
        for (OrderItemDto itemDto : orderDto.getItems()) {
            boolean available;
            try {
                available = supplierClient.checkAvailability(itemDto.getDrugId(), itemDto.getQuantity());
            } catch (Exception e) {
                throw new IllegalArgumentException("Error checking availability for drug ID: " + itemDto.getDrugId());
            }
            if (!available) {
                throw new IllegalArgumentException("Insufficient inventory for drug ID: " + itemDto.getDrugId());
            }
        }

        // 3. Create Order
        Order order = new Order();
        order.setDoctorId(orderDto.getDoctorId());
        order.setStatus(OrderStatus.NEW);
        
        List<OrderItem> items = orderDto.getItems().stream().map(dto -> {
            OrderItem item = new OrderItem();
            item.setDrugId(dto.getDrugId());
            item.setQuantity(dto.getQuantity());
            item.setOrder(order);
            return item;
        }).collect(Collectors.toList());
        order.setItems(items);

        Order savedOrder = orderRepository.save(order);
        return mapToDto(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponseDto verifyOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.NEW) {
            throw new IllegalArgumentException("Only NEW orders can be verified.");
        }

        // Deduct inventory before verifying
        for (OrderItem item : order.getItems()) {
            supplierClient.deductInventory(item.getDrugId(), item.getQuantity());
        }

        order.setStatus(OrderStatus.VERIFIED);
        return mapToDto(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponseDto markAsPickedUp(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        if (order.getStatus() != OrderStatus.VERIFIED) {
            throw new IllegalArgumentException("Only VERIFIED orders can be marked as picked up.");
        }

        order.setStatus(OrderStatus.PICKED_UP);
        return mapToDto(orderRepository.save(order));
    }

    @Override
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private OrderResponseDto mapToDto(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setId(order.getId());
        dto.setDoctorId(order.getDoctorId());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setItems(order.getItems().stream().map(i -> new OrderItemDto(i.getDrugId(), i.getQuantity())).collect(Collectors.toList()));
        return dto;
    }
}

package com.pharmacy.order.service;

import com.pharmacy.order.client.SupplierClient;
import com.pharmacy.order.client.UserClient;
import com.pharmacy.order.dto.OrderDto;
import com.pharmacy.order.dto.OrderItemDto;
import com.pharmacy.order.dto.OrderResponseDto;
import com.pharmacy.order.entity.Order;
import com.pharmacy.order.entity.OrderStatus;
import com.pharmacy.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserClient userClient;

    @Mock
    private SupplierClient supplierClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    private OrderDto orderDto;
    private Order order;

    @BeforeEach
    void setUp() {
        OrderItemDto itemDto = new OrderItemDto(10L, 2);
        orderDto = new OrderDto(1L, List.of(itemDto));

        order = new Order();
        order.setId(100L);
        order.setDoctorId(1L);
        order.setStatus(OrderStatus.NEW);
        order.setItems(List.of());
    }

    @Test
    void testPlaceOrder_Success() {
        when(userClient.getUserById(1L)).thenReturn(new Object());
        when(supplierClient.checkAvailability(10L, 2)).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponseDto response = orderService.placeOrder(orderDto);

        assertNotNull(response);
        assertEquals(order.getId(), response.getId());
        assertEquals(OrderStatus.NEW, response.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testPlaceOrder_InvalidUser() {
        when(userClient.getUserById(1L)).thenThrow(new RuntimeException("Not found"));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            orderService.placeOrder(orderDto);
        });

        assertEquals("Invalid Doctor ID or User Service unavailable.", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }
}

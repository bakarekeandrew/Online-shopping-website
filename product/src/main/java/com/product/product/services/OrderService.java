package com.product.product.services;

import com.product.product.dto.OrderDTO;
import com.product.product.models.Order;
import com.product.product.models.Customer;
import com.product.product.models.Product;
import com.product.product.repository.OrderRepository;
import com.product.product.repository.CustomerRepository;
import com.product.product.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ProductRepository productRepository;

    public OrderDTO createOrder(OrderDTO dto) {
        Order order = toEntity(dto);
        return toDTO(orderRepository.save(order));
    }

    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Optional<OrderDTO> getOrderById(Long id) {
        return orderRepository.findById(id).map(this::toDTO);
    }

    public OrderDTO updateOrder(Long id, OrderDTO dto) {
        return orderRepository.findById(id)
                .map(order -> {
                    if (dto.getCustomerId() != null) {
                        customerRepository.findById(dto.getCustomerId()).ifPresent(order::setCustomer);
                    }
                    // Note: Product management should be done through OrderItems, not directly
                    // This would require a more complex implementation with OrderItemService
                    order.setOrderDate(dto.getOrderDate());
                    if (dto.getStatus() != null) {
                        order.setStatus(Order.OrderStatus.valueOf(dto.getStatus()));
                    }
                    order.setTotalAmount(dto.getTotalAmount());
                    return toDTO(orderRepository.save(order));
                })
                .orElse(null);
    }

    public boolean deleteOrder(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Manual mapping methods
    private OrderDTO toDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        if (order.getCustomer() != null) dto.setCustomerId(order.getCustomer().getId());
        // Note: Product IDs should be extracted from orderItems, but for now we'll leave it empty
        // This would require iterating through orderItems to get product IDs
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus().name());
        dto.setTotalAmount(order.getTotalAmount());
        return dto;
    }

    private Order toEntity(OrderDTO dto) {
        Order order = new Order();
        order.setId(dto.getId());
        if (dto.getCustomerId() != null) {
            customerRepository.findById(dto.getCustomerId()).ifPresent(order::setCustomer);
        }
        // Note: Product management should be done through OrderItems, not directly
        // This would require a more complex implementation with OrderItemService
        order.setOrderDate(dto.getOrderDate());
        if (dto.getStatus() != null) {
            order.setStatus(Order.OrderStatus.valueOf(dto.getStatus()));
        }
        order.setTotalAmount(dto.getTotalAmount());
        return order;
    }
} 
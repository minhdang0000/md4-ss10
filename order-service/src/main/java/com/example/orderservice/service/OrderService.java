package com.example.orderservice.service;

import com.example.orderservice.model.dto.OrderRequest;
import com.example.orderservice.model.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Order createOrder(OrderRequest request) {
        Order order = orderRepository.save(
                Order.builder()
                        .customerName(request.getCustomerName())
                        .email(request.getEmail())
                        .total(request.getTotal())
                        .build()
        );
        kafkaTemplate.send("order-created",
                String.valueOf(order.getId()),
                order.getEmail()
        ).whenComplete((result, error) -> {
            if(error != null) {
                log.error("Khong the gui duoc thong tin di");
            }else{
                log.info("Partition={}, offset={}",
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            }
        });
        return order;
    }
}

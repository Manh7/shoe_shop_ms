package com.ducmanh.order_service.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private String orderId;

    private String userId;

    private LocalDateTime orderDate;

    private String status;

    private int totalAmount;

    private List<OrderDetailResponse> orderDetails;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String paymentMethod;
}

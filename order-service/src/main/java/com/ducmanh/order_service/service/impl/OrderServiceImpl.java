package com.ducmanh.order_service.service.impl;

import com.ducmanh.order_service.constant.OrderStatus;
import com.ducmanh.order_service.dto.ApiResponse;
import com.ducmanh.order_service.dto.request.OrderDetailRequest;
import com.ducmanh.order_service.dto.request.OrderRequest;
import com.ducmanh.order_service.dto.request.StatusRequest;
import com.ducmanh.order_service.dto.response.OrderDetailResponse;
import com.ducmanh.order_service.dto.response.OrderResponse;
import com.ducmanh.order_service.dto.response.ProductResponse;
import com.ducmanh.order_service.entity.Order;
import com.ducmanh.order_service.entity.OrderDetail;
import com.ducmanh.order_service.httpClient.ProductClient;
import com.ducmanh.order_service.mapper.OrderDetailMapper;
import com.ducmanh.order_service.mapper.OrderMapper;
import com.ducmanh.order_service.repository.OrderDetailRepository;
import com.ducmanh.order_service.repository.OrderRepository;
import com.ducmanh.order_service.service.OrderDetailService;
import com.ducmanh.order_service.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductClient productClient;
    private final OrderDetailMapper orderDetailMapper;
    private final OrderDetailService orderDetailService;
    private final OrderDetailRepository orderDetailRepository;


    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        // 1) Tính totalAmount dựa trên giá từ product-service
        int totalAmount = 0;
        for (OrderDetailRequest d : request.getOrderDetails()) {
            ApiResponse<ProductResponse> product = productClient.getProductById(d.getProductId());

            int price = product.getResult().getPrice();   // lấy giá thật
            d.setPricePerUnit(price);

            int lineTotal = d.getQuantity() * price;
            d.setTotalPrice(lineTotal);

            totalAmount += lineTotal;
        }

        // 2) Save Order trước để có orderId
        Order order = orderMapper.toOrder(request);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING);
        order = orderRepository.save(order);

        log.info("saved orderId={}", order.getOrderId());

        // 3) Save OrderDetail sau (đảm bảo có order_id) + gom response để trả về
        List<OrderDetailResponse> savedDetails = new ArrayList<>();

        for (OrderDetailRequest d : request.getOrderDetails()) {

            OrderDetail od = orderDetailMapper.toOrderDetail(d);

            // QUAN TRỌNG: gán order object để JPA ghi order_id
            od.setOrder(order);

            // giá và total bạn đã tính ở bước 1 (d có rồi), mapStruct có thể map sang
            // hoặc set lại cho chắc:
            od.setPricePerUnit(d.getPricePerUnit());
            od.setTotalPrice(d.getTotalPrice());

            OrderDetail savedEntity = orderDetailRepository.save(od);

            savedDetails.add(orderDetailMapper.toOrderDetailResponse(savedEntity));
        }

        // 4) Build response trả về cả orderId + list detailIds
        OrderResponse resp = orderMapper.toOrderResponse(order);
        resp.setOrderDetails(savedDetails);
        return resp;
    }

    @Override
    public OrderResponse createOrder1(OrderRequest request) {
        // 1) tính giá + totalAmount
        int totalAmount = 0;
        for (OrderDetailRequest d : request.getOrderDetails()) {
            int price = productClient.getProductById(d.getProductId()).getResult().getPrice();
            d.setPricePerUnit(price);
            d.setTotalPrice(d.getQuantity() * price);
            totalAmount += d.getTotalPrice();
        }

        // 2) save order
        Order order = orderMapper.toOrder(request);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());

        // 3) build orderDetails, set order vào từng detail
        for (OrderDetailRequest d : request.getOrderDetails()) {
            OrderDetail od = orderDetailMapper.toOrderDetail(d);
            od.setPricePerUnit(d.getPricePerUnit());
            od.setTotalPrice(d.getTotalPrice());

            // QUAN TRỌNG
            od.setOrder(order);

            order.getOrderDetails().add(od);
        }

        // 4) cần cascade ALL ở Order.orderDetails để save 1 lần
        Order saved = orderRepository.save(order);

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    public OrderResponse getById(String orderId) {
        Order order = orderRepository.findByOrderId(orderId);
        return orderMapper.toOrderResponse(order);
    }

    @Override
    public Page<OrderResponse> getAll(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Order> orderPage = orderRepository.findAll(pageable);
        Page<OrderResponse> orderResponsePage = orderPage.map(orderMapper :: toOrderResponse);
        return orderResponsePage;
    }

    @Override
    public OrderResponse confirmPaymentMethod(String orderId, String paymentMethod) {
        Order order = orderRepository.findByOrderId(orderId);
        OrderResponse orderResponse = orderMapper.toOrderResponse(order);
        orderResponse.setPaymentMethod(paymentMethod);
        return orderResponse;
    }

    @Override
    public void updateOrderStatus(String orderId, StatusRequest request) {
        Order order= orderRepository.findById(orderId).orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setStatus(request.getStatus());

//        OrderResponse orderResponse = orderMapper.toOrderResponse(order);
        orderRepository.save(order);
    }


}


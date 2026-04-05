package tch.com.identityservice.service;

import tch.com.identityservice.dto.request.transporter.UpdateTransportStatusRequest;
import tch.com.identityservice.dto.response.transporter.OrderDetailResponse;

import java.util.List;

public interface TransporterOrderService {
    List<OrderDetailResponse> getAllOrders(String status, int page, int size);

    OrderDetailResponse getOrderDetail(Integer orderId);

    OrderDetailResponse updateTransportStatus(UpdateTransportStatusRequest request);
}
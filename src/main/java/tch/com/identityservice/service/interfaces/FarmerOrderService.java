package tch.com.identityservice.service.interfaces;

import org.springframework.data.domain.Pageable;
import tch.com.identityservice.dto.request.farmer.OrderConfirmDeliveryRequest;
import tch.com.identityservice.dto.request.farmer.OrderFilterRequest;
import tch.com.identityservice.dto.response.farmer.OrderDetailResponse;
import tch.com.identityservice.dto.response.farmer.OrderListResponse;
import tch.com.identityservice.entity.Order.OrderStatus;
import tch.com.identityservice.entity.User;

public interface FarmerOrderService {

    /**
     * Lấy danh sách đơn hàng của nông dân
     */
    OrderListResponse getOrders(User farmer, OrderFilterRequest filterRequest);

    /**
     * Lấy chi tiết đơn hàng
     */
    OrderDetailResponse getOrderDetail(User farmer, Integer orderId);

    /**
     * Lấy thông tin vận chuyển của đơn hàng
     */
    OrderDetailResponse getOrderTransportDetail(User farmer, Integer orderId);

    /**
     * Xác nhận đơn hàng đã giao thành công
     */
    OrderDetailResponse confirmOrderDelivery(User farmer, OrderConfirmDeliveryRequest request);

    /**
     * Lấy số lượng đơn hàng theo từng trạng thái
     */
    OrderCountSummary getOrderCounts(User farmer);

    /**
     * Class để chứa số lượng đơn hàng theo trạng thái
     */
    class OrderCountSummary {
        private long pendingCount;
        private long confirmedCount;
        private long shippingCount;
        private long deliveredCount;
        private long completedCount;
        private long cancelledCount;
        private long totalCount;

        // Getters and setters
        public long getPendingCount() {
            return pendingCount;
        }

        public void setPendingCount(long pendingCount) {
            this.pendingCount = pendingCount;
        }

        public long getConfirmedCount() {
            return confirmedCount;
        }

        public void setConfirmedCount(long confirmedCount) {
            this.confirmedCount = confirmedCount;
        }

        public long getShippingCount() {
            return shippingCount;
        }

        public void setShippingCount(long shippingCount) {
            this.shippingCount = shippingCount;
        }

        public long getDeliveredCount() {
            return deliveredCount;
        }

        public void setDeliveredCount(long deliveredCount) {
            this.deliveredCount = deliveredCount;
        }

        public long getCompletedCount() {
            return completedCount;
        }

        public void setCompletedCount(long completedCount) {
            this.completedCount = completedCount;
        }

        public long getCancelledCount() {
            return cancelledCount;
        }

        public void setCancelledCount(long cancelledCount) {
            this.cancelledCount = cancelledCount;
        }

        public long getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(long totalCount) {
            this.totalCount = totalCount;
        }
    }
}
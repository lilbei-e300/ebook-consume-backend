package tch.com.identityservice.service;

import org.springframework.data.domain.Pageable;
import tch.com.identityservice.dto.order.CancelOrderRequest;
import tch.com.identityservice.dto.order.OrderListDto;
import tch.com.identityservice.dto.order.OrderTrackingDto;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.User;

/**
 * Service interface để xử lý việc theo dõi đơn hàng
 */
public interface OrderTrackingService {

    /**
     * Lấy danh sách đơn hàng của người tiêu dùng
     * 
     * @param user     Người tiêu dùng
     * @param status   Trạng thái đơn hàng (có thể null)
     * @param keyword  Từ khóa tìm kiếm (có thể null)
     * @param pageable Thông tin phân trang
     * @return Danh sách đơn hàng theo trang
     */
    OrderListDto.OrderListResponse getConsumerOrders(User user, Order.OrderStatus status, String keyword,
            Pageable pageable);

    /**
     * Lấy thông tin chi tiết của một đơn hàng và trạng thái vận chuyển
     * 
     * @param user    Người tiêu dùng
     * @param orderId ID của đơn hàng
     * @return Chi tiết đơn hàng
     */
    OrderTrackingDto getOrderDetails(User user, Integer orderId);

    /**
     * Hủy đơn hàng
     * 
     * @param user    Người tiêu dùng
     * @param orderId ID của đơn hàng
     * @param request Thông tin yêu cầu hủy đơn hàng
     * @return Chi tiết đơn hàng sau khi hủy
     */
    OrderTrackingDto cancelOrder(User user, Integer orderId, CancelOrderRequest request);

    /**
     * Lấy danh sách đơn hàng đang hoạt động (chưa hoàn thành hoặc hủy)
     * 
     * @param user     Người tiêu dùng
     * @param pageable Thông tin phân trang
     * @return Danh sách đơn hàng đang hoạt động
     */
    OrderListDto.OrderListResponse getActiveOrders(User user, Pageable pageable);

    /**
     * Lấy lịch sử đơn hàng (đã hoàn thành hoặc đã hủy)
     * 
     * @param user     Người tiêu dùng
     * @param pageable Thông tin phân trang
     * @return Lịch sử đơn hàng
     */
    OrderListDto.OrderListResponse getOrderHistory(User user, Pageable pageable);
}
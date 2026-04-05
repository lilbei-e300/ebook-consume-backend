package tch.com.identityservice.service.interfaces;

import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.response.OrderResponse;
import tch.com.identityservice.entity.Cart;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.User;

public interface OrderService {
    /**
     * Tạo đơn hàng từ giỏ hàng
     * 
     * @param user Người dùng đặt hàng
     * @param cart Giỏ hàng
     * @return Thông tin đơn hàng kèm mã QR
     */
    OrderResponse createOrderFromCart(User user, Cart cart);

    /**
     * Lấy thông tin đơn hàng theo ID và người dùng
     * 
     * @param orderId  ID của đơn hàng
     * @param consumer Người dùng
     * @return Thông tin đơn hàng
     * @throws ResourceNotFoundException nếu không tìm thấy đơn hàng
     */
    @Transactional(readOnly = true)
    Order getOrderByIdAndConsumer(Integer orderId, User consumer);
}
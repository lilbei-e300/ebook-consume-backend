package tch.com.identityservice.service;

import tch.com.identityservice.dto.cart.AddToCartRequest;
import tch.com.identityservice.dto.cart.CartDto;
import tch.com.identityservice.dto.cart.UpdateCartItemRequest;
import tch.com.identityservice.entity.User;

/**
 * Service interface for cart operations
 */
public interface CartService {

    /**
     * Lấy thông tin giỏ hàng của người dùng
     * 
     * @param user người dùng hiện tại
     * @return DTO chứa thông tin giỏ hàng
     */
    CartDto getCart(User user);

    /**
     * Thêm sản phẩm vào giỏ hàng hoặc cập nhật số lượng nếu đã có
     * 
     * @param user    người dùng hiện tại
     * @param request thông tin sản phẩm cần thêm
     * @return giỏ hàng sau khi cập nhật
     */
    CartDto addToCart(User user, AddToCartRequest request);

    /**
     * Cập nhật số lượng sản phẩm trong giỏ hàng
     * 
     * @param user      người dùng hiện tại
     * @param productId ID của sản phẩm cần cập nhật
     * @param request   thông tin cập nhật
     * @return giỏ hàng sau khi cập nhật
     */
    CartDto updateCartItem(User user, Integer productId, UpdateCartItemRequest request);

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     * 
     * @param user      người dùng hiện tại
     * @param productId ID của sản phẩm cần xóa
     * @return giỏ hàng sau khi cập nhật
     */
    CartDto removeFromCart(User user, Integer productId);

    /**
     * Xóa tất cả sản phẩm khỏi giỏ hàng
     * 
     * @param user người dùng hiện tại
     * @return giỏ hàng rỗng
     */
    CartDto clearCart(User user);
}
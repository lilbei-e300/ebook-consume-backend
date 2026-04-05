package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Cart;
import tch.com.identityservice.entity.CartItem;
import tch.com.identityservice.entity.Product;

import java.util.List;
import java.util.Optional;

/**
 * Repository để quản lý các mặt hàng trong giỏ hàng
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    /**
     * Tìm tất cả các mặt hàng trong một giỏ hàng
     * 
     * @param cart giỏ hàng
     * @return danh sách các mặt hàng
     */
    List<CartItem> findByCart(Cart cart);

    /**
     * Tìm một mặt hàng cụ thể trong giỏ hàng
     * 
     * @param cart    giỏ hàng
     * @param product sản phẩm
     * @return Optional của mặt hàng trong giỏ hàng
     */
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    /**
     * Tìm một mặt hàng cụ thể trong giỏ hàng sử dụng ID
     * 
     * @param cartId    ID của giỏ hàng
     * @param productId ID của sản phẩm
     * @return Optional của mặt hàng trong giỏ hàng
     */
    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.product.id = :productId")
    Optional<CartItem> findByCartIdAndProductId(@Param("cartId") Integer cartId, @Param("productId") Integer productId);

    /**
     * Xóa một mặt hàng cụ thể khỏi giỏ hàng sử dụng ID
     * 
     * @param cartId    ID của giỏ hàng
     * @param productId ID của sản phẩm
     */
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.product.id = :productId")
    void deleteByCartIdAndProductId(@Param("cartId") Integer cartId, @Param("productId") Integer productId);

    /**
     * Kiểm tra xem một sản phẩm đã có trong giỏ hàng chưa
     * 
     * @param cart    giỏ hàng
     * @param product sản phẩm
     * @return true nếu sản phẩm đã có trong giỏ hàng
     */
    boolean existsByCartAndProduct(Cart cart, Product product);

    /**
     * Kiểm tra xem một sản phẩm đã có trong giỏ hàng chưa sử dụng ID
     * 
     * @param cartId    ID của giỏ hàng
     * @param productId ID của sản phẩm
     * @return true nếu sản phẩm đã có trong giỏ hàng
     */
    @Query("SELECT COUNT(ci) > 0 FROM CartItem ci WHERE ci.cart.id = :cartId AND ci.product.id = :productId")
    boolean existsByCartIdAndProductId(@Param("cartId") Integer cartId, @Param("productId") Integer productId);

    /**
     * Xóa tất cả các mặt hàng trong một giỏ hàng
     * 
     * @param cart giỏ hàng
     */
    @Modifying
    void deleteByCart(Cart cart);

    /**
     * Xóa một mặt hàng cụ thể khỏi giỏ hàng
     * 
     * @param cart    giỏ hàng
     * @param product sản phẩm
     */
    @Modifying
    void deleteByCartAndProduct(Cart cart, Product product);

    /**
     * Đếm số lượng mặt hàng trong giỏ hàng
     * 
     * @param cart giỏ hàng
     * @return số lượng mặt hàng
     */
    long countByCart(Cart cart);

    /**
     * Cập nhật số lượng của một mặt hàng trong giỏ hàng
     * 
     * @param cartId    ID của giỏ hàng
     * @param productId ID của sản phẩm
     * @param quantity  Số lượng mới
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.quantity = :quantity WHERE ci.cart.id = :cartId AND ci.product.id = :productId")
    void updateQuantityByCartIdAndProductId(@Param("cartId") Integer cartId, @Param("productId") Integer productId,
            @Param("quantity") Integer quantity);
}
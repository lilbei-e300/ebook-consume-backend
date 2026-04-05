package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.OrderItem;
import tch.com.identityservice.entity.Product;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
    List<OrderItem> findByOrder(Order order);

    List<OrderItem> findByProduct(Product product);

    void deleteByOrder(Order order);

    /**
     * Tìm danh sách các mục trong đơn hàng
     */
    List<OrderItem> findByOrderId(Integer orderId);

    /**
     * Tìm một mục trong đơn hàng dựa vào orderId và productId
     */
    Optional<OrderItem> findByOrderIdAndProductId(Integer orderId, Integer productId);

    /**
     * Đếm số lượng mục trong đơn hàng
     */
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.order.id = :orderId")
    long countByOrderId(@Param("orderId") Integer orderId);

    /**
     * Tìm danh sách các mục trong đơn hàng của nông dân
     */
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.farmer.id = :farmerId")
    List<OrderItem> findByOrder_FarmerId(@Param("farmerId") Integer farmerId);
}
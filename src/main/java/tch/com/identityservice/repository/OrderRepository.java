package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.Transporter;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.entity.Order.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
        List<Order> findByConsumer(User consumer);

        List<Order> findByFarmer(Farmer farmer);

        List<Order> findByTransporter(Transporter transporter);

        List<Order> findByStatus(Order.OrderStatus status);

        /**
         * Tìm đơn hàng của consumer theo id
         */
        @Query("SELECT o FROM Order o WHERE o.id = :orderId AND o.consumer.id = :consumerId")
        Optional<Order> findByIdAndConsumerId(@Param("orderId") Integer orderId,
                        @Param("consumerId") Integer consumerId);

        /**
         * Tìm tất cả đơn hàng của người tiêu dùng với phân trang và có thể lọc theo
         * trạng thái và từ khóa
         */
        @Query("SELECT o FROM Order o WHERE o.consumer.id = :consumerId " +
                        "AND (:status IS NULL OR o.status = :status) " +
                        "AND (:keyword IS NULL OR CAST(o.id AS string) LIKE CONCAT('%', :keyword, '%') " +
                        "     OR LOWER(o.shippingAddress) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                        "ORDER BY o.createdAt DESC")
        Page<Order> findConsumerOrders(
                        @Param("consumerId") Integer consumerId,
                        @Param("status") OrderStatus status,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        /**
         * Tìm các đơn hàng đang active của người tiêu dùng (chưa hoàn thành hoặc hủy)
         */
        @Query("SELECT o FROM Order o WHERE o.consumer.id = :consumerId " +
                        "AND o.status NOT IN ('delivered', 'cancelled') " +
                        "ORDER BY o.createdAt DESC")
        Page<Order> findConsumerActiveOrders(
                        @Param("consumerId") Integer consumerId,
                        Pageable pageable);

        /**
         * Tìm lịch sử đơn hàng của người tiêu dùng (đã hoàn thành hoặc đã hủy)
         */
        @Query("SELECT o FROM Order o WHERE o.consumer.id = :consumerId " +
                        "AND o.status IN ('delivered', 'cancelled') " +
                        "ORDER BY o.createdAt DESC")
        Page<Order> findConsumerOrderHistory(
                        @Param("consumerId") Integer consumerId,
                        Pageable pageable);

        /**
         * Đếm số lượng đơn hàng theo trạng thái của người tiêu dùng
         */
        @Query("SELECT COUNT(o) FROM Order o WHERE o.consumer.id = :consumerId AND o.status = :status")
        long countByConsumerIdAndStatus(
                        @Param("consumerId") Integer consumerId,
                        @Param("status") OrderStatus status);

        @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN ?1 AND ?2")
        List<Order> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

        @Query("SELECT o FROM Order o WHERE o.consumer.id = ?1 AND o.status = ?2")
        List<Order> findByConsumerIdAndStatus(Integer consumerId, Order.OrderStatus status);

        @Query("SELECT o FROM Order o WHERE o.farmer.id = ?1 AND o.status = ?2")
        List<Order> findByFarmerIdAndStatus(Integer farmerId, Order.OrderStatus status);

        @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.farmer.id = :farmerId AND o.status = :status AND o.createdAt BETWEEN :startDate AND :endDate")
        List<Order> findByFarmerIdAndStatusWithItems(
                        @Param("farmerId") Integer farmerId,
                        @Param("status") Order.OrderStatus status,
                        @Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        @Query(value = "SELECT o FROM Order o WHERE o.transporter.id = :transporterId ORDER BY o.createdAt DESC")
        List<Order> findTop5ByTransporterIdOrderByCreatedAtDesc(@Param("transporterId") Integer transporterId,
                        Pageable pageable);

        Page<Order> findByTransporterIdOrderByCreatedAtDesc(Integer transporterId, Pageable pageable);

        /**
         * Tìm đơn hàng theo id và farmerId
         */
        @Query("SELECT o FROM Order o WHERE o.id = :orderId AND o.farmer.id = :farmerId")
        Optional<Order> findByIdAndFarmerId(@Param("orderId") Integer orderId, @Param("farmerId") Integer farmerId);

        /**
         * Tìm các đơn hàng đang xử lý của nông dân
         */
        @Query("SELECT o FROM Order o WHERE o.farmer.id = :farmerId " +
                        "AND (:status IS NULL OR o.status = :status) " +
                        "AND (:keyword IS NULL OR LOWER(o.consumer.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                        "AND o.status NOT IN ('completed', 'cancelled')")
        Page<Order> findFarmerActiveOrders(
                        @Param("farmerId") Integer farmerId,
                        @Param("status") OrderStatus status,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        /**
         * Tìm các đơn hàng đã hoàn thành hoặc đã hủy của nông dân
         */
        @Query("SELECT o FROM Order o WHERE o.farmer.id = :farmerId " +
                        "AND (:keyword IS NULL OR LOWER(o.consumer.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
                        "AND o.status IN ('completed', 'cancelled')")
        Page<Order> findFarmerCompletedOrders(
                        @Param("farmerId") Integer farmerId,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        /**
         * Đếm số lượng đơn hàng theo trạng thái của nông dân
         */
        @Query("SELECT COUNT(o) FROM Order o WHERE o.farmer.id = :farmerId AND o.status = :status")
        long countByFarmerIdAndStatus(
                        @Param("farmerId") Integer farmerId,
                        @Param("status") OrderStatus status);

        /**
         * Đếm tổng số đơn hàng của một nông dân
         */
        @Query("SELECT COUNT(o) FROM Order o WHERE o.farmer.id = :farmerId")
        Long countByFarmerId(@Param("farmerId") Integer farmerId);

        @Query("SELECT COUNT(o) FROM Order o JOIN o.items i WHERE o.consumer = :consumer " +
                        "AND i.product.farmer = :farmer")
        Long countByConsumerAndProductFarmer(@Param("consumer") User consumer, @Param("farmer") Farmer farmer);

        @Query("SELECT SUM(i.price * i.quantity) FROM Order o JOIN o.items i " +
                        "WHERE o.consumer.id = :consumerId AND i.product.farmer.id = :farmerId")
        Double sumTotalAmountByConsumerAndProductFarmer(@Param("consumerId") Integer consumerId,
                        @Param("farmerId") Integer farmerId);

        @Query("SELECT MAX(o.createdAt) FROM Order o JOIN o.items i " +
                        "WHERE o.consumer.id = :consumerId AND i.product.farmer.id = :farmerId")
        LocalDateTime findLastOrderDateByConsumerAndProductFarmer(@Param("consumerId") Integer consumerId,
                        @Param("farmerId") Integer farmerId);

        Optional<Order> findByIdAndConsumer(Integer id, User consumer);
}
package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.TransportationUpdate;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransportationUpdateRepository extends JpaRepository<TransportationUpdate, Integer> {

    /**
     * Tìm danh sách cập nhật vận chuyển của đơn hàng, sắp xếp theo thời gian cập
     * nhật mới nhất
     */
    List<TransportationUpdate> findByOrderIdOrderByUpdateTimeDesc(Integer orderId);

    /**
     * Tìm tất cả cập nhật vận chuyển của một đơn hàng, sắp xếp theo thời gian cập
     * nhật giảm dần (mới nhất trước)
     */
    @Query("SELECT tu FROM TransportationUpdate tu WHERE tu.order.id = :orderId ORDER BY tu.updateTime DESC")
    List<TransportationUpdate> findByOrderId(@Param("orderId") Integer orderId);

    /**
     * Tìm cập nhật vận chuyển mới nhất của một đơn hàng
     */
    @Query("SELECT tu FROM TransportationUpdate tu WHERE tu.order.id = :orderId ORDER BY tu.updateTime DESC")
    Optional<TransportationUpdate> findLatestByOrderId(@Param("orderId") Integer orderId);

    /**
     * Tìm tất cả cập nhật vận chuyển của các đơn hàng của một người tiêu dùng
     */
    @Query("SELECT tu FROM TransportationUpdate tu WHERE tu.order.consumer.id = :consumerId ORDER BY tu.updateTime DESC")
    List<TransportationUpdate> findByConsumerId(@Param("consumerId") Integer consumerId);

    /**
     * Tìm tất cả cập nhật vận chuyển theo trạng thái và đơn hàng
     */
    @Query("SELECT tu FROM TransportationUpdate tu WHERE tu.order.id = :orderId AND tu.status = :status ORDER BY tu.updateTime DESC")
    List<TransportationUpdate> findByOrderIdAndStatus(@Param("orderId") Integer orderId,
            @Param("status") TransportationUpdate.TransportStatus status);
}
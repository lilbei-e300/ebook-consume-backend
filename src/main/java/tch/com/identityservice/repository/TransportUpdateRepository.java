package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.TransportationUpdate;
import tch.com.identityservice.entity.TransportationUpdate.TransportStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransportUpdateRepository extends JpaRepository<TransportationUpdate, Integer> {

    List<TransportationUpdate> findByOrder(Order order);

    List<TransportationUpdate> findByOrderOrderByUpdateTimeDesc(Order order);

    /**
     * Tìm danh sách cập nhật vận chuyển của đơn hàng, sắp xếp theo thời gian cập
     * nhật mới nhất
     */
    @Query("SELECT t FROM TransportationUpdate t WHERE t.order.id = :orderId ORDER BY t.updateTime DESC")
    List<TransportationUpdate> findByOrderIdOrderByUpdateTimeDesc(@Param("orderId") Integer orderId);

    /**
     * Tìm cập nhật vận chuyển theo id đơn hàng và trạng thái
     */
    @Query("SELECT t FROM TransportationUpdate t WHERE t.order.id = :orderId AND t.status = :status")
    Optional<TransportationUpdate> findByOrderIdAndStatus(@Param("orderId") Integer orderId,
            @Param("status") TransportStatus status);
}
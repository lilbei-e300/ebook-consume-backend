package tch.com.identityservice.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.ProductView;
import tch.com.identityservice.entity.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository quản lý dữ liệu lượt xem sản phẩm
 */
@Repository
public interface ProductViewRepository extends JpaRepository<ProductView, Integer> {

    /**
     * Tìm tất cả lượt xem của một người dùng
     */
    List<ProductView> findByUser(User user);

    /**
     * Tìm tất cả lượt xem của một sản phẩm
     */
    List<ProductView> findByProduct(Product product);

    /**
     * Đếm tổng số lượt xem của một sản phẩm
     */
    Long countByProduct(Product product);

    /**
     * Tìm kiếm lượt xem của sản phẩm trong khoảng thời gian
     */
    @Query("SELECT pv FROM ProductView pv WHERE pv.product.id = :productId AND pv.viewTime BETWEEN :startTime AND :endTime")
    List<ProductView> findProductViewsInTimeRange(
            @Param("productId") Integer productId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * Lấy danh sách sản phẩm đã xem của người dùng, sắp xếp theo thời gian mới nhất
     */
    @Query("SELECT pv.product FROM ProductView pv WHERE pv.user.id = :userId ORDER BY pv.viewTime DESC")
    List<Product> findRecentlyViewedProductsByUser(@Param("userId") Integer userId, Pageable pageable);
}
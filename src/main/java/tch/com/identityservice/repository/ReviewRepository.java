package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.Review;
import tch.com.identityservice.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer>, JpaSpecificationExecutor<Review> {
        List<Review> findByConsumer(User consumer);

        Page<Review> findByProduct(Product product, Pageable pageable);

        List<Review> findByProduct(Product product);

        List<Review> findByOrder(Order order);

        Optional<Review> findByConsumerAndProductAndOrder(User consumer, Product product, Order order);

        @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = ?1")
        Double getAverageRatingByProductId(Integer productId);

        @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = ?1 AND r.rating = ?2")
        Long countByProductIdAndRating(Integer productId, Integer rating);

        /**
         * Tạo Specification để tìm đánh giá của một sản phẩm
         */
        default Specification<Review> belongsToProduct(Product product) {
                return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("product"), product);
        }

        /**
         * Đếm tổng số đánh giá cho tất cả sản phẩm của một nông dân
         */
        @Query("SELECT COUNT(r) FROM Review r WHERE r.product.farmer.id = :farmerId")
        Long countByFarmerId(@Param("farmerId") Integer farmerId);

        /**
         * Tính điểm đánh giá trung bình cho tất cả sản phẩm của một nông dân
         */
        @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.farmer.id = :farmerId")
        Double getAverageRatingByFarmerId(@Param("farmerId") Integer farmerId);

        /**
         * Tìm đánh giá gần nhất của một khách hàng cho sản phẩm của một nông dân cụ thể
         */
        @Query("SELECT r FROM Review r WHERE r.consumer.id = :consumerId AND r.product.farmer.id = :farmerId " +
                        "ORDER BY r.createdAt DESC LIMIT 1")
        Optional<Review> findLastReviewByConsumerAndProductFarmer(@Param("consumerId") Integer consumerId,
                        @Param("farmerId") Integer farmerId);
}
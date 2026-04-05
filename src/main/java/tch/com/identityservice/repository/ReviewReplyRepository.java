package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Review;
import tch.com.identityservice.entity.ReviewReply;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewReplyRepository extends JpaRepository<ReviewReply, Integer> {

        /**
         * Tìm phản hồi cho đánh giá cụ thể
         */
        Optional<ReviewReply> findByReview(Review review);

        /**
         * Tìm tất cả phản hồi của một nông dân
         */
        Page<ReviewReply> findByFarmer(Farmer farmer, Pageable pageable);

        /**
         * Tìm tất cả phản hồi cho các đánh giá của một sản phẩm
         */
        @Query("SELECT rr FROM ReviewReply rr WHERE rr.review.product.id = :productId AND rr.farmer.id = :farmerId")
        Page<ReviewReply> findByProductAndFarmer(@Param("productId") Integer productId,
                        @Param("farmerId") Integer farmerId,
                        Pageable pageable);

        /**
         * Kiểm tra một đánh giá đã được phản hồi chưa
         */
        boolean existsByReview(Review review);

        /**
         * Đếm số lượng đánh giá chưa phản hồi của nông dân
         */
        @Query("SELECT COUNT(r) FROM Review r WHERE r.product.farmer.id = :farmerId " +
                        "AND NOT EXISTS (SELECT rr FROM ReviewReply rr WHERE rr.review = r)")
        Long countUnrepliedReviews(@Param("farmerId") Integer farmerId);

        /**
         * Tìm các đánh giá chưa phản hồi của nông dân
         */
        @Query("SELECT r FROM Review r WHERE r.product.farmer.id = :farmerId " +
                        "AND NOT EXISTS (SELECT rr FROM ReviewReply rr WHERE rr.review = r)")
        Page<Review> findUnrepliedReviews(@Param("farmerId") Integer farmerId, Pageable pageable);
}
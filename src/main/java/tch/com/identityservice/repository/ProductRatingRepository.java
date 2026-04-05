package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.ProductRating;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRatingRepository extends JpaRepository<ProductRating, Integer> {
    List<ProductRating> findByProductId(Integer productId);

    List<ProductRating> findByUserId(Integer userId);

    Optional<ProductRating> findByOrderIdAndProductId(Integer orderId, Integer productId);

    boolean existsByOrderIdAndProductId(Integer orderId, Integer productId);
}
package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.ProductReview;
import tch.com.identityservice.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Integer> {
    List<ProductReview> findByProduct(Product product);

    List<ProductReview> findByAdmin(User admin);

    Optional<ProductReview> findFirstByProductOrderByReviewDateDesc(Product product);

    List<ProductReview> findByProductOrderByReviewDateDesc(Product product);
}
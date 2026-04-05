package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.ProductOrigin;

import java.util.Optional;

@Repository
public interface ProductOriginRepository extends JpaRepository<ProductOrigin, Integer> {

    Optional<ProductOrigin> findByProduct(Product product);

    Optional<ProductOrigin> findByProductId(Integer productId);

}
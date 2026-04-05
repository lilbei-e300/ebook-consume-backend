package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer>, JpaSpecificationExecutor<Product> {
        List<Product> findByFarmer(Farmer farmer);

        List<Product> findByCategory(String category);

        List<Product> findByStatus(Product.ProductStatus status);

        Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

        @Query("SELECT p FROM Product p WHERE p.price BETWEEN ?1 AND ?2")
        List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

        @Query("SELECT p FROM Product p WHERE p.stock > 0 AND p.status = 'approved'")
        List<Product> findAvailableProducts();

        /**
         * Tìm sản phẩm cùng danh mục nhưng loại trừ sản phẩm hiện tại
         */
        List<Product> findByCategoryAndStatusAndIdNot(String category, Product.ProductStatus status, Integer productId,
                        Pageable pageable);

        /**
         * Tìm sản phẩm cùng nông dân nhưng loại trừ sản phẩm hiện tại
         */
        List<Product> findByFarmerAndStatusAndIdNot(Farmer farmer, Product.ProductStatus status, Integer productId,
                        Pageable pageable);

        /**
         * Đếm số lượng sản phẩm của một nông dân
         */
        @Query("SELECT COUNT(p) FROM Product p WHERE p.farmer.id = :farmerId")
        Long countByFarmerId(@Param("farmerId") Integer farmerId);

        /**
         * Tìm sản phẩm theo mã QR
         */
        Optional<Product> findByQrCode(String qrCode);

        @Query("SELECT COUNT(p) FROM Product p WHERE p.createdAt BETWEEN :startDate AND :endDate")
        Long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        @Query("SELECT COUNT(p) FROM Product p WHERE p.sellStatus = :status")
        Long countByStatus(@Param("status") Product.SellStatus status);

        Long countByFarmer(Farmer farmer);
}
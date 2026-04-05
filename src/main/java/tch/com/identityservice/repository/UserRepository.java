package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.entity.User.AccountStatus;
import tch.com.identityservice.entity.User.UserRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
        boolean existsByUsername(String username);

        Optional<User> findByUsername(String username);

        Optional<User> findByEmail(String email);

        boolean existsByEmail(String email);

        // Tìm kiếm người dùng với nhiều điều kiện
        @Query("SELECT u FROM User u WHERE " +
                        "(:keyword IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
                        "(:role IS NULL OR u.role = :role) AND " +
                        "(:status IS NULL OR u.status = :status)")
        Page<User> findBySearchCriteria(
                        @Param("keyword") String keyword,
                        @Param("role") UserRole role,
                        @Param("status") AccountStatus status,
                        Pageable pageable);

        // Đếm số lượng người dùng theo vai trò
        @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
        Long countByRole(@Param("role") User.UserRole role);

        // Đếm số lượng người dùng theo trạng thái
        long countByStatus(AccountStatus status);

        // Đếm số lượng người dùng theo vai trò và trạng thái
        long countByRoleAndStatus(UserRole role, AccountStatus status);

        List<User> findByRole(UserRole role);

        /**
         * Tìm danh sách khách hàng đã tương tác với nông dân (đặt hàng, nhắn tin, đánh
         * giá)
         */
        @Query("SELECT DISTINCT u FROM User u WHERE u.id IN (" +
        // Khách hàng đã đặt hàng từ nông dân
                        "SELECT o.consumer.id FROM Order o JOIN o.items i WHERE i.product.farmer.id = :farmerId "
                        +
                        "UNION " +
                        // Khách hàng đã nhắn tin với nông dân
                        "SELECT m.sender.id FROM Message m WHERE m.receiver.id = :farmerId " +
                        "UNION " +
                        // Khách hàng đã đánh giá sản phẩm của nông dân
                        "SELECT r.consumer.id FROM Review r WHERE r.product.farmer.id = :farmerId" +
                        ") " +
                        "AND (:keyword IS NULL OR CONCAT(u.fullName, ' ', u.email, ' ', u.phone) LIKE CONCAT('%', :keyword, '%'))")
        Page<User> findCustomersInteractedWithFarmer(@Param("farmerId") Integer farmerId,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
        Long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        @Query("SELECT COUNT(u) FROM User u WHERE u.lastLogin BETWEEN :startDate AND :endDate")
        Long countByLastLoginBetween(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        @Query("SELECT u FROM User u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
        Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);
}

package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Cart;
import tch.com.identityservice.entity.User;

import java.util.Optional;

/**
 * Repository để quản lý giỏ hàng
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    /**
     * Tìm giỏ hàng của một người dùng
     * 
     * @param user người dùng
     * @return Optional của giỏ hàng
     */
    Optional<Cart> findByUser(User user);

    /**
     * Kiểm tra xem người dùng đã có giỏ hàng chưa
     * 
     * @param user người dùng
     * @return true nếu người dùng đã có giỏ hàng
     */
    boolean existsByUser(User user);
}
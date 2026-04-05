package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.User;

import java.util.Optional;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Integer> {
    Optional<Farmer> findByUser(User user);

    boolean existsByFarmName(String farmName);

    /**
     * Tìm Farmer theo ID của User
     */
    @Query("SELECT f FROM Farmer f WHERE f.user.id = :userId")
    Optional<Farmer> findByUserId(@Param("userId") Integer userId);

    /**
     * Kiểm tra xem một Farmer có tồn tại với User ID cụ thể không
     */
    boolean existsByUserId(Integer userId);

    /**
     * Tìm Farmer theo username của User
     */
    @Query("SELECT f FROM Farmer f WHERE f.user.username = :username")
    Optional<Farmer> findByUsername(@Param("username") String username);
}
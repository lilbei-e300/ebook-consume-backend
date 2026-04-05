package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Transporter;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.entity.Transporter.TransporterStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransporterRepository extends JpaRepository<Transporter, Integer> {
        Optional<Transporter> findByUser(User user);

        List<Transporter> findByStatus(TransporterStatus status);

        Optional<Transporter> findByIdAndStatus(Integer id, TransporterStatus status);

        Page<Transporter> findByStatus(TransporterStatus status, Pageable pageable);

        @Query("SELECT t FROM Transporter t WHERE " +
                        "(:companyName IS NULL OR LOWER(t.companyName) LIKE LOWER(CONCAT('%', :companyName, '%'))) AND "
                        +
                        "(:serviceArea IS NULL OR LOWER(t.serviceArea) LIKE LOWER(CONCAT('%', :serviceArea, '%'))) AND "
                        +
                        "(:status IS NULL OR t.status = :status) AND " +
                        "(:minOrdersCompleted IS NULL OR t.totalOrdersCompleted >= :minOrdersCompleted)")
        Page<Transporter> findByFilters(
                        @Param("companyName") String companyName,
                        @Param("serviceArea") String serviceArea,
                        @Param("status") TransporterStatus status,
                        @Param("minOrdersCompleted") Integer minOrdersCompleted,
                        Pageable pageable);

        @Query("SELECT t FROM Transporter t " +
                        "JOIN t.user u " +
                        "WHERE t.status = :activeStatus AND " +
                        "(:serviceArea IS NULL OR LOWER(t.serviceArea) LIKE LOWER(CONCAT('%', :serviceArea, '%')))")
        List<Transporter> findAvailableTransportersByServiceArea(
                        @Param("serviceArea") String serviceArea,
                        @Param("activeStatus") TransporterStatus activeStatus);

        @Query("SELECT COUNT(o) FROM Order o WHERE o.transporter.id = :transporterId AND o.status = 'shipping'")
        Long countActiveOrdersByTransporterId(@Param("transporterId") Integer transporterId);

        @Query("SELECT t FROM Transporter t " +
                        "WHERE t.status = :activeStatus " +
                        "ORDER BY t.rating DESC")
        Page<Transporter> findTopRatedTransporters(
                        @Param("activeStatus") TransporterStatus activeStatus,
                        Pageable pageable);
}
package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.TransporterReview;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransporterReviewRepository extends JpaRepository<TransporterReview, Long> {

    Page<TransporterReview> findByTransporterId(Integer transporterId, Pageable pageable);

    List<TransporterReview> findByTransporterIdAndStatus(Integer transporterId, TransporterReview.ReviewStatus status);

    @Query("SELECT AVG(r.rating) FROM TransporterReview r WHERE r.transporter.id = :transporterId")
    BigDecimal calculateAverageRatingByTransporterId(@Param("transporterId") Integer transporterId);

    @Query("SELECT AVG(r.deliverySpeedRating) FROM TransporterReview r WHERE r.transporter.id = :transporterId")
    BigDecimal calculateAverageDeliverySpeedRatingByTransporterId(@Param("transporterId") Integer transporterId);

    @Query("SELECT AVG(r.reliabilityRating) FROM TransporterReview r WHERE r.transporter.id = :transporterId")
    BigDecimal calculateAverageReliabilityRatingByTransporterId(@Param("transporterId") Integer transporterId);

    @Query("SELECT AVG(r.communicationRating) FROM TransporterReview r WHERE r.transporter.id = :transporterId")
    BigDecimal calculateAverageCommunicationRatingByTransporterId(@Param("transporterId") Integer transporterId);

    @Query("SELECT AVG(r.problemResolutionRating) FROM TransporterReview r WHERE r.transporter.id = :transporterId")
    BigDecimal calculateAverageProblemResolutionRatingByTransporterId(@Param("transporterId") Integer transporterId);

    @Query("SELECT COUNT(r) FROM TransporterReview r WHERE r.transporter.id = :transporterId")
    Long countByTransporterId(@Param("transporterId") Integer transporterId);
}
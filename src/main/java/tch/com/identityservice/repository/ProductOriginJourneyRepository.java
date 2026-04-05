package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.ProductOriginJourney;

import java.util.List;

@Repository
public interface ProductOriginJourneyRepository extends JpaRepository<ProductOriginJourney, Integer> {

    List<ProductOriginJourney> findByProductOrderByTimestampAsc(Product product);

    List<ProductOriginJourney> findByProductIdOrderByTimestampAsc(Integer productId);

}
package tch.com.identityservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.ProductRatingRequest;
import tch.com.identityservice.dto.ProductRatingResponse;
import tch.com.identityservice.entity.ProductRating;
import tch.com.identityservice.exception.BadRequestException;
import tch.com.identityservice.repository.ProductRatingRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductRatingService {
    private final ProductRatingRepository productRatingRepository;

    @Transactional
    public ProductRatingResponse createRating(Integer userId, ProductRatingRequest request) {
        // Kiểm tra xem đã đánh giá chưa
        if (productRatingRepository.existsByOrderIdAndProductId(request.getOrderId(), request.getProductId())) {
            throw new BadRequestException("Bạn đã đánh giá sản phẩm này trong đơn hàng này");
        }

        // TODO: Kiểm tra đơn hàng đã hoàn thành chưa
        // TODO: Kiểm tra người dùng có quyền đánh giá không

        ProductRating rating = new ProductRating();
        rating.setUserId(userId);
        rating.setProductId(request.getProductId());
        rating.setOrderId(request.getOrderId());
        rating.setRating(request.getRating());
        rating.setComment(request.getComment());
        rating.setImageUrls(request.getImageUrls());
        rating.setCreatedAt(LocalDateTime.now());
        rating.setApproved(false);

        ProductRating savedRating = productRatingRepository.save(rating);
        return convertToResponse(savedRating);
    }

    @Transactional
    public ProductRatingResponse updateRating(Integer userId, Integer ratingId, ProductRatingRequest request) {
        ProductRating rating = productRatingRepository.findById(ratingId)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy đánh giá"));

        // Kiểm tra quyền sửa
        if (!rating.getUserId().equals(userId)) {
            throw new BadRequestException("Bạn không có quyền sửa đánh giá này");
        }

        // Kiểm tra thời gian sửa (24h)
        if (rating.getCreatedAt().plusHours(24).isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Không thể sửa đánh giá sau 24 giờ");
        }

        rating.setRating(request.getRating());
        rating.setComment(request.getComment());
        rating.setImageUrls(request.getImageUrls());
        rating.setUpdatedAt(LocalDateTime.now());

        ProductRating updatedRating = productRatingRepository.save(rating);
        return convertToResponse(updatedRating);
    }

    public List<ProductRatingResponse> getProductRatings(Integer productId) {
        return productRatingRepository.findByProductId(productId).stream()
                .filter(ProductRating::isApproved)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<ProductRatingResponse> getUserRatings(Integer userId) {
        return productRatingRepository.findByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private ProductRatingResponse convertToResponse(ProductRating rating) {
        ProductRatingResponse response = new ProductRatingResponse();
        response.setId(rating.getId());
        response.setUserId(rating.getUserId());
        response.setProductId(rating.getProductId());
        response.setOrderId(rating.getOrderId());
        response.setRating(rating.getRating());
        response.setComment(rating.getComment());
        response.setImageUrls(rating.getImageUrls());
        response.setCreatedAt(rating.getCreatedAt());
        response.setUpdatedAt(rating.getUpdatedAt());
        response.setApproved(rating.isApproved());
        return response;
    }
}
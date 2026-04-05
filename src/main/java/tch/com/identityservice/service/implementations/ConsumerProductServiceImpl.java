package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.consumer.ProductSearchRequest;
import tch.com.identityservice.dto.response.consumer.ProductDetailResponse;
import tch.com.identityservice.dto.response.consumer.ProductSearchResponse;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.*;
import tch.com.identityservice.service.interfaces.ConsumerProductService;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConsumerProductServiceImpl implements ConsumerProductService {

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewReplyRepository reviewReplyRepository;
    private final ProductViewRepository productViewRepository;

    @Override
    @Transactional(readOnly = true)
    public ProductSearchResponse searchProducts(ProductSearchRequest request, User user) {
        // Tạo các tiêu chí tìm kiếm
        Specification<Product> spec = createSearchSpecification(request);

        // Tạo cấu hình phân trang và sắp xếp
        Sort sort = createSort(request);
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        // Thực hiện tìm kiếm
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // Chuyển đổi kết quả thành DTO
        List<ProductSearchResponse.ProductDto> productDtos = convertToProductDtos(productPage.getContent());

        // Lấy danh sách danh mục gợi ý
        List<String> suggestedCategories = getPopularCategories();

        // Tạo response
        return ProductSearchResponse.builder()
                .products(productDtos)
                .totalProducts(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .currentPage(request.getPage())
                .pageSize(request.getSize())
                .suggestedCategories(suggestedCategories)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getPopularCategories() {
        // TODO: Implement logic để lấy các danh mục phổ biến từ database
        // Hiện tại trả về danh sách hardcode để demo
        return Arrays.asList("Rau củ", "Trái cây", "Thịt", "Thủy hải sản", "Gạo", "Đồ khô");
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSearchResponse.ProductDto> getSuggestedProducts(User user, int limit) {
        // TODO: Implement logic để lấy sản phẩm gợi ý dựa trên lịch sử người dùng
        // Hiện tại trả về các sản phẩm có sẵn trong hệ thống

        // Tạo cấu hình phân trang
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());

        // Chỉ lấy sản phẩm đã được duyệt và đang bán
        Specification<Product> spec = (root, query, criteriaBuilder) -> {
            return criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("status"), Product.ProductStatus.approved),
                    criteriaBuilder.equal(root.get("sellStatus"), Product.SellStatus.approved));
        };

        // Thực hiện tìm kiếm
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // Chuyển đổi kết quả thành DTO
        return convertToProductDtos(productPage.getContent());
    }

    @Override
    @Transactional
    public ProductDetailResponse getProductDetail(Integer productId, User user) {
        // Lấy thông tin sản phẩm
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        // Kiểm tra trạng thái sản phẩm
        if (product.getStatus() != Product.ProductStatus.approved) {
            throw new AppException(ErrorCode.PRODUCT_NOT_AVAILABLE);
        }

        // Lưu lại lượt xem sản phẩm nếu người dùng đã đăng nhập
        if (user != null) {
            saveProductView(product, user);
        }

        // Lấy thông tin đánh giá
        Double averageRating = reviewRepository.getAverageRatingByProductId(productId);
        Long totalReviews = reviewRepository.count(reviewRepository.belongsToProduct(product));

        // Lấy 10 đánh giá mới nhất
        Page<Review> reviewsPage = reviewRepository.findByProduct(
                product, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")));

        List<ProductDetailResponse.ReviewSummary> reviewSummaries = reviewsPage.getContent().stream()
                .map(review -> {
                    // Tìm phản hồi của nông dân (nếu có)
                    ProductDetailResponse.FarmerReply farmerReply = null;
                    Optional<ReviewReply> replyOpt = reviewReplyRepository.findByReview(review);

                    if (replyOpt.isPresent()) {
                        ReviewReply reply = replyOpt.get();
                        farmerReply = ProductDetailResponse.FarmerReply.builder()
                                .content(reply.getContent())
                                .repliedAt(reply.getRepliedAt())
                                .isHighlighted(reply.getIsHighlighted())
                                .build();
                    }

                    // Lấy thông tin người dùng an toàn (kiểm tra null)
                    String consumerName = review.getConsumer().getFullName();
                    String consumerAvatar = review.getConsumer().getImageUrl();

                    return ProductDetailResponse.ReviewSummary.builder()
                            .id(review.getId())
                            .consumerName(consumerName)
                            .consumerAvatar(consumerAvatar)
                            .rating(review.getRating())
                            .comment(review.getComment())
                            .createdAt(review.getCreatedAt())
                            .farmerReply(farmerReply)
                            .build();
                })
                .collect(Collectors.toList());

        // Lấy thông tin nông dân
        Farmer farmer = product.getFarmer();
        User farmerUser = farmer.getUser();

        Double farmerRating = reviewRepository.getAverageRatingByFarmerId(farmer.getId());
        Long totalProducts = productRepository.countByFarmerId(farmer.getId());

        ProductDetailResponse.FarmerInfo farmerInfo = ProductDetailResponse.FarmerInfo.builder()
                .id(farmer.getId())
                .fullName(farmerUser.getFullName())
                .farmName(farmer.getFarmName())
                .farmAddress(farmer.getFarmAddress())
                .certification(farmer.getCertification())
                .bio(farmer.getBio())
                .imageUrl(farmerUser.getImageUrl())
                .averageRating(farmerRating)
                .totalProducts(totalProducts)
                .build();

        // Lấy sản phẩm liên quan (cùng danh mục hoặc cùng nông dân)
        List<Product> relatedProductsFromCategory = productRepository.findByCategoryAndStatusAndIdNot(
                product.getCategory(), Product.ProductStatus.approved, product.getId(),
                PageRequest.of(0, 3));

        List<Product> relatedProductsFromFarmer = productRepository.findByFarmerAndStatusAndIdNot(
                farmer, Product.ProductStatus.approved, product.getId(),
                PageRequest.of(0, 2));

        List<Product> combinedRelatedProducts = new ArrayList<>();
        combinedRelatedProducts.addAll(relatedProductsFromCategory);
        combinedRelatedProducts.addAll(relatedProductsFromFarmer);

        // Loại bỏ trùng lặp và chỉ lấy tối đa 5 sản phẩm
        List<ProductDetailResponse.RelatedProduct> relatedProducts = combinedRelatedProducts.stream()
                .distinct()
                .limit(5)
                .map(relatedProduct -> {
                    String mainImage = relatedProduct.getImages().isEmpty() ? null
                            : relatedProduct.getImages().get(0).getImageUrl();

                    Double rating = reviewRepository.getAverageRatingByProductId(relatedProduct.getId());

                    return ProductDetailResponse.RelatedProduct.builder()
                            .id(relatedProduct.getId())
                            .name(relatedProduct.getName())
                            .price(relatedProduct.getPrice())
                            .category(relatedProduct.getCategory())
                            .imageUrl(mainImage)
                            .averageRating(rating)
                            .build();
                })
                .collect(Collectors.toList());

        // Tạo response
        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .originInfo(product.getOriginInfo())
                .imageUrls(product.getImages().stream()
                        .map(ProductImage::getImageUrl)
                        .collect(Collectors.toList()))
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .isAvailable(product.getStock() > 0 &&
                        product.getSellStatus() == Product.SellStatus.approved)
                .averageRating(averageRating)
                .totalReviews(totalReviews)
                .reviews(reviewSummaries)
                .farmer(farmerInfo)
                .relatedProducts(relatedProducts)
                .build();
    }

    /**
     * Lưu thông tin lượt xem sản phẩm của người dùng
     */
    private void saveProductView(Product product, User user) {
        ProductView productView = ProductView.builder()
                .product(product)
                .user(user)
                .viewTime(LocalDateTime.now())
                .build();

        productViewRepository.save(productView);
    }

    /**
     * Tạo Specification cho tìm kiếm sản phẩm dựa trên các tiêu chí
     */
    private Specification<Product> createSearchSpecification(ProductSearchRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Chỉ hiển thị sản phẩm đã được phê duyệt và đang bán
            predicates.add(criteriaBuilder.equal(root.get("status"), Product.ProductStatus.approved));
            predicates.add(criteriaBuilder.equal(root.get("sellStatus"), Product.SellStatus.approved));

            // Tìm theo từ khóa (trong tên và mô tả)
            if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
                String keyword = "%" + request.getKeyword().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), keyword),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), keyword)));
            }

            // Lọc theo danh mục
            if (request.getCategory() != null && !request.getCategory().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("category"), request.getCategory()));
            }

            // Lọc theo nguồn gốc
            if (request.getOrigin() != null && !request.getOrigin().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("originInfo")),
                        "%" + request.getOrigin().toLowerCase() + "%"));
            }

            // Lọc theo khoảng giá
            if (request.getMinPrice() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), request.getMinPrice()));
            }

            if (request.getMaxPrice() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), request.getMaxPrice()));
            }

            // Chỉ lấy sản phẩm còn hàng
            predicates.add(criteriaBuilder.greaterThan(root.get("stock"), 0));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Tạo cấu hình Sort dựa trên request
     */
    private Sort createSort(ProductSearchRequest request) {
        String sortBy = "createdAt"; // Mặc định sắp xếp theo thời gian tạo

        if (request.getSortBy() != null) {
            switch (request.getSortBy().toLowerCase()) {
                case "price":
                    sortBy = "price";
                    break;
                case "name":
                    sortBy = "name";
                    break;
                // Không cần sort theo rating vì rating được tính từ bảng Review, không nằm
                // trong Product
            }
        }

        Sort.Direction direction = Sort.Direction.DESC; // Mặc định giảm dần

        if (request.getSortDirection() != null && request.getSortDirection().equalsIgnoreCase("asc")) {
            direction = Sort.Direction.ASC;
        }

        return Sort.by(direction, sortBy);
    }

    /**
     * Chuyển đổi danh sách Product sang ProductDto
     */
    private List<ProductSearchResponse.ProductDto> convertToProductDtos(List<Product> products) {
        return products.stream().map(product -> {
            // Lấy hình ảnh đầu tiên của sản phẩm nếu có
            String imageUrl = product.getImages().stream()
                    .findFirst()
                    .map(ProductImage::getImageUrl)
                    .orElse(null);

            // Lấy đánh giá trung bình và số lượng đánh giá
            Double averageRating = reviewRepository.getAverageRatingByProductId(product.getId());
            Long reviewCount = reviewRepository.countByProductIdAndRating(product.getId(), null);

            // Tạo mô tả ngắn từ mô tả đầy đủ
            String shortDescription = product.getDescription();
            if (shortDescription != null && shortDescription.length() > 100) {
                shortDescription = shortDescription.substring(0, 97) + "...";
            }

            return ProductSearchResponse.ProductDto.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .shortDescription(shortDescription)
                    .price(product.getPrice())
                    .imageUrl(imageUrl)
                    .category(product.getCategory())
                    .originInfo(product.getOriginInfo())
                    .farmerName(product.getFarmer().getFarmName())
                    .averageRating(averageRating)
                    .reviewCount(reviewCount)
                    .stock(product.getStock())
                    .createdAt(product.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }
}
package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.dto.request.farmer.ProductRequest;
import tch.com.identityservice.dto.request.farmer.ProductSellStatusUpdateRequest;
import tch.com.identityservice.dto.request.farmer.SellProductRequest;
import tch.com.identityservice.dto.response.farmer.ProductListResponse;
import tch.com.identityservice.dto.response.farmer.ProductResponse;
import tch.com.identityservice.dto.response.farmer.ProductStatusResponse;
import tch.com.identityservice.dto.response.farmer.SellableProductListResponse;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.Product.SellStatus;
import tch.com.identityservice.entity.ProductImage;
import tch.com.identityservice.entity.SystemLog;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.NotificationRepository;
import tch.com.identityservice.repository.ProductImageRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.repository.SystemLogRepository;
import tch.com.identityservice.service.interfaces.FarmerProductService;
import tch.com.identityservice.service.interfaces.FileStorageService;
import tch.com.identityservice.service.interfaces.MarketplaceIntegrationService;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class FarmerProductServiceImpl implements FarmerProductService {

    ProductRepository productRepository;
    ProductImageRepository productImageRepository;
    FarmerRepository farmerRepository;
    SystemLogRepository systemLogRepository;
    FileStorageService fileStorageService;
    NotificationRepository notificationRepository;
    MarketplaceIntegrationService marketplaceIntegrationService;

    @Override
    public ProductListResponse getProducts(User user, String keyword, String category,
            String status, int page, int size) {
        // Kiểm tra quyền nông dân
        validateFarmer(user);

        Farmer farmer = farmerRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));

        // Tạo đối tượng Pageable cho phân trang và sắp xếp
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));

        // Tìm kiếm sản phẩm theo các điều kiện
        Page<Product> productPage;

        // Tạo các điều kiện tìm kiếm
        Specification<Product> spec = Specification.where((root, query, cb) -> cb.equal(root.get("farmer"), farmer));

        if (keyword != null && !keyword.trim().isEmpty()) {
            spec = spec
                    .and((root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
        }

        if (category != null && !category.trim().isEmpty()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
        }

        if (status != null && !status.trim().isEmpty()) {
            try {
                Product.ProductStatus productStatus = Product.ProductStatus.valueOf(status);
                spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), productStatus));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status value: {}", status);
            }
        }

        productPage = productRepository.findAll(spec, pageable);

        // Chuyển đổi kết quả sang DTO
        List<ProductResponse> productResponses = productPage.getContent().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());

        // Tạo response
        return ProductListResponse.builder()
                .products(productResponses)
                .page(productPage.getNumber())
                .size(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .build();
    }

    @Override
    public ProductResponse getProductDetail(User user, Integer productId) {
        // Kiểm tra quyền nông dân
        validateFarmer(user);

        Farmer farmer = farmerRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));

        // Tìm sản phẩm
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền xem sản phẩm này");
        }

        return mapToProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(User user, ProductRequest request) {
        // Kiểm tra quyền nông dân
        validateFarmer(user);

        Farmer farmer = farmerRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));

        // Tạo sản phẩm mới
        Product product = Product.builder()
                .farmer(farmer)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .originInfo(request.getOriginInfo())
                .status(Product.ProductStatus.pending) // Mặc định là chờ duyệt
                .sellStatus(Product.SellStatus.draft) // Mặc định là draft
                .images(new ArrayList<>())
                .build();

        Product savedProduct = productRepository.save(product);

        // Thêm hình ảnh nếu có
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            for (String imageUrl : request.getImageUrls()) {
                ProductImage image = ProductImage.builder()
                        .product(savedProduct)
                        .imageUrl(imageUrl)
                        .uploadedAt(LocalDateTime.now())
                        .build();

                savedProduct.getImages().add(image);
            }

            savedProduct = productRepository.save(savedProduct);
        }

        // Ghi log
        SystemLog systemLog = SystemLog.builder()
                .user(user)
                .action("PRODUCT_CREATED")
                .message("Tạo sản phẩm mới: " + savedProduct.getName())
                .logLevel("INFO")
                .source("FARMER_PRODUCT")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        log.info("Nông dân {} đã tạo sản phẩm mới: {}", user.getUsername(), savedProduct.getName());

        return mapToProductResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(User user, Integer productId, ProductRequest request) {
        // Kiểm tra quyền nông dân
        validateFarmer(user);

        Farmer farmer = farmerRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));

        // Tìm sản phẩm
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền cập nhật sản phẩm này");
        }

        // Kiểm tra trạng thái sản phẩm
        if (product.getStatus() != Product.ProductStatus.pending
                && product.getStatus() != Product.ProductStatus.rejected) {
            throw new AppException(ErrorCode.INVALID_REQUEST,
                    "Chỉ có thể cập nhật sản phẩm ở trạng thái chờ duyệt hoặc bị từ chối");
        }

        // Cập nhật thông tin sản phẩm
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        product.setOriginInfo(request.getOriginInfo());
        product.setStatus(Product.ProductStatus.pending); // Đặt lại trạng thái chờ duyệt khi cập nhật

        Product updatedProduct = productRepository.save(product);

        // Ghi log
        SystemLog systemLog = SystemLog.builder()
                .user(user)
                .action("PRODUCT_UPDATED")
                .message("Cập nhật sản phẩm: " + updatedProduct.getName())
                .logLevel("INFO")
                .source("FARMER_PRODUCT")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        log.info("Nông dân {} đã cập nhật sản phẩm: {}", user.getUsername(), updatedProduct.getName());

        return mapToProductResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(User user, Integer productId) {
        // Kiểm tra quyền nông dân
        validateFarmer(user);

        Farmer farmer = farmerRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));

        // Tìm sản phẩm
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền xóa sản phẩm này");
        }

        // Kiểm tra trạng thái sản phẩm
        if (product.getStatus() == Product.ProductStatus.approved) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Không thể xóa sản phẩm đã được duyệt");
        }

        // Xóa sản phẩm
        productRepository.delete(product);

        // Ghi log
        SystemLog systemLog = SystemLog.builder()
                .user(user)
                .action("PRODUCT_DELETED")
                .message("Xóa sản phẩm: " + product.getName())
                .logLevel("INFO")
                .source("FARMER_PRODUCT")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        log.info("Nông dân {} đã xóa sản phẩm: {}", user.getUsername(), product.getName());
    }

    @Override
    @Transactional
    public List<String> uploadProductImages(User user, Integer productId, List<MultipartFile> images) {
        // Kiểm tra quyền nông dân
        validateFarmer(user);

        Farmer farmer = farmerRepository.findById(user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));

        // Tìm sản phẩm
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền cập nhật sản phẩm này");
        }

        // Kiểm tra số lượng hình ảnh
        if (images.size() > 5) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Chỉ được upload tối đa 5 hình ảnh");
        }

        List<String> imageUrls = new ArrayList<>();

        // Upload từng hình ảnh
        for (MultipartFile image : images) {
            // Kiểm tra file
            if (image == null || image.isEmpty()) {
                log.error("File hình ảnh không được để trống");
                throw new AppException(ErrorCode.INVALID_REQUEST, "File hình ảnh không được để trống");
            }

            // Kiểm tra kích thước file
            if (image.getSize() > 5 * 1024 * 1024) { // 5MB
                log.error("Kích thước hình ảnh vượt quá 5MB: {} bytes", image.getSize());
                throw new AppException(ErrorCode.INVALID_REQUEST, "Kích thước hình ảnh không được vượt quá 5MB");
            }

            // Kiểm tra định dạng file
            String contentType = image.getContentType();
            log.info("Content-Type của hình ảnh: {}", contentType);

            if (contentType == null) {
                log.error("Content-Type của hình ảnh là null");
                throw new AppException(ErrorCode.INVALID_REQUEST, "Content-Type của hình ảnh không được để trống");
            }

            if (!contentType.equals("image/jpeg") && !contentType.equals("image/png")) {
                log.error("Định dạng hình ảnh không được hỗ trợ: {}", contentType);
                throw new AppException(ErrorCode.INVALID_REQUEST, "Chỉ hỗ trợ định dạng JPG/PNG");
            }

            // Upload file
            log.info("Đang upload hình ảnh cho sản phẩm ID: {}", productId);
            String imageUrl = fileStorageService.storeFile(image, "products/" + product.getId());
            imageUrls.add(imageUrl);
            log.info("Đã upload hình ảnh thành công: {}", imageUrl);

            // Lưu thông tin hình ảnh
            ProductImage productImage = ProductImage.builder()
                    .product(product)
                    .imageUrl(imageUrl)
                    .uploadedAt(LocalDateTime.now())
                    .build();

            productImageRepository.save(productImage);
            log.info("Đã lưu thông tin hình ảnh vào database");
        }

        // Ghi log
        SystemLog systemLog = SystemLog.builder()
                .user(user)
                .action("PRODUCT_IMAGES_UPLOADED")
                .message("Upload " + images.size() + " hình ảnh cho sản phẩm: " + product.getName())
                .logLevel("INFO")
                .source("FARMER_PRODUCT")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        log.info("Nông dân {} đã upload {} hình ảnh cho sản phẩm: {}",
                user.getUsername(), images.size(), product.getName());

        return imageUrls;
    }

    @Override
    @Transactional
    public SellableProductListResponse getSellableProducts(User farmer, String keyword, String category, int page,
            int size) {
        // Kiểm tra farmer
        Farmer farmerEntity = getFarmerEntity(farmer);

        // Tạo pageable từ thông tin trang và kích thước
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());

        // Tạo specification để lọc sản phẩm
        Specification<Product> spec = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Lọc theo nông dân
            predicates.add(builder.equal(root.get("farmer"), farmerEntity));

            // Chỉ lấy sản phẩm đã được duyệt bởi admin và chưa đăng bán
            predicates.add(builder.equal(root.get("status"), Product.ProductStatus.approved));
            predicates.add(builder.equal(root.get("sellStatus"), Product.SellStatus.draft));

            // Tìm kiếm theo từ khóa nếu có
            if (keyword != null && !keyword.isEmpty()) {
                String likeKeyword = "%" + keyword.toLowerCase() + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("name")), likeKeyword),
                        builder.like(builder.lower(root.get("description")), likeKeyword)));
            }

            // Lọc theo danh mục nếu có
            if (category != null && !category.isEmpty()) {
                predicates.add(builder.equal(root.get("category"), category));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };

        // Thực hiện truy vấn với specification
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // Chuyển đổi kết quả thành response DTO
        List<ProductResponse> productResponses = productPage.getContent().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());

        return SellableProductListResponse.builder()
                .products(productResponses)
                .totalPages(productPage.getTotalPages())
                .totalItems(productPage.getTotalElements())
                .currentPage(productPage.getNumber())
                .build();
    }

    @Override
    @Transactional
    public ProductStatusResponse sellProduct(User farmer, SellProductRequest request) {
        // Kiểm tra farmer
        Farmer farmerEntity = getFarmerEntity(farmer);

        // Tìm sản phẩm theo ID
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu sản phẩm
        if (!product.getFarmer().getId().equals(farmerEntity.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền đăng bán sản phẩm này");
        }

        // Kiểm tra sản phẩm đã được admin duyệt chưa
        if (product.getStatus() != Product.ProductStatus.approved) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Sản phẩm chưa được admin phê duyệt");
        }

        // Kiểm tra sản phẩm đã được đăng bán chưa
        if (product.getSellStatus() != Product.SellStatus.draft) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Sản phẩm này đã được đăng bán");
        }

        // Cập nhật trạng thái đăng bán thành approved
        product.setSellStatus(Product.SellStatus.approved);

        // Lưu sản phẩm
        product = productRepository.save(product);

        // Đăng sản phẩm lên eBay
        boolean postedToEbay = marketplaceIntegrationService.postToEbaySandbox(product);
        if (!postedToEbay) {
            log.warn("Không thể đăng sản phẩm {} lên eBay", product.getName());
            // Nếu đăng lên eBay thất bại, vẫn cho phép đăng bán trên hệ thống
            // nhưng ghi log để theo dõi
            SystemLog ebayLog = SystemLog.builder()
                    .user(farmer)
                    .action("EBAY_POST_FAILED")
                    .message("Không thể đăng sản phẩm " + product.getName() + " lên eBay")
                    .logLevel("WARN")
                    .source("EBAY_INTEGRATION")
                    .timestamp(LocalDateTime.now())
                    .build();
            systemLogRepository.save(ebayLog);
        } else {
            // Nếu đăng lên eBay thành công, ghi log thành công
            SystemLog ebayLog = SystemLog.builder()
                    .user(farmer)
                    .action("EBAY_POST_SUCCESS")
                    .message("Đăng sản phẩm " + product.getName() + " lên eBay thành công")
                    .logLevel("INFO")
                    .source("EBAY_INTEGRATION")
                    .timestamp(LocalDateTime.now())
                    .build();
            systemLogRepository.save(ebayLog);
        }

        // Ghi log hệ thống
        SystemLog systemLog = SystemLog.builder()
                .user(farmer)
                .action("SELL_PRODUCT")
                .message("Nông dân " + farmer.getFullName() + " đã đăng bán sản phẩm " + product.getName())
                .logLevel("INFO")
                .source("PRODUCT_FARMER")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        return ProductStatusResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .sellStatus(product.getSellStatus())
                .lastUpdated(product.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional
    public ProductStatusResponse updateSellStatus(User farmer, ProductSellStatusUpdateRequest request) {
        // Kiểm tra farmer
        Farmer farmerEntity = getFarmerEntity(farmer);

        // Tìm sản phẩm theo ID
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu sản phẩm
        if (!product.getFarmer().getId().equals(farmerEntity.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền cập nhật sản phẩm này");
        }

        // Kiểm tra trạng thái hiện tại và mới
        SellStatus currentStatus = product.getSellStatus();
        SellStatus newStatus = request.getNewStatus();

        // Kiểm tra logic chuyển trạng thái
        // Nông dân có thể chuyển từ approved về draft (hủy đăng bán)
        if (currentStatus == SellStatus.approved && newStatus == SellStatus.draft) {
            // Nếu sản phẩm đã được đăng lên eBay, hủy nó
            if (product.getEbayItemId() != null && !product.getEbayItemId().isEmpty()) {
                try {
                    boolean success = marketplaceIntegrationService.deleteFromEbaySandbox(product);
                    if (!success) {
                        log.error("Không thể hủy sản phẩm trên eBay. Product ID: {}, eBay Item ID: {}",
                                product.getId(), product.getEbayItemId());
                    }
                } catch (Exception e) {
                    log.error("Lỗi khi hủy sản phẩm trên eBay: {}", e.getMessage());
                }
            }

            product.setSellStatus(newStatus);
            product = productRepository.save(product);

            // Ghi log hệ thống
            SystemLog log = SystemLog.builder()
                    .user(farmer)
                    .action("CANCEL_SELL_PRODUCT")
                    .message("Nông dân hủy đăng bán sản phẩm ID: " + product.getId() + ", Tên: " + product.getName() +
                            ". Lý do: " + request.getNote())
                    .logLevel("INFO")
                    .source("FARMER_PRODUCT")
                    .timestamp(LocalDateTime.now())
                    .build();
            systemLogRepository.save(log);
        } else {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Thay đổi trạng thái không hợp lệ");
        }

        // Trả về trạng thái sản phẩm
        return ProductStatusResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .sellStatus(product.getSellStatus())
                .lastUpdated(product.getUpdatedAt())
                .build();
    }

    @Override
    public ProductStatusResponse getProductSellStatus(User farmer, Integer productId) {
        // Kiểm tra farmer
        Farmer farmerEntity = getFarmerEntity(farmer);

        // Tìm sản phẩm theo ID
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        // Kiểm tra quyền sở hữu sản phẩm
        if (!product.getFarmer().getId().equals(farmerEntity.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền xem sản phẩm này");
        }

        // Trả về trạng thái sản phẩm
        return ProductStatusResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .sellStatus(product.getSellStatus())
                .rejectionReason(product.getRejectionReason())
                .lastUpdated(product.getUpdatedAt())
                .build();
    }

    @Override
    public ProductListResponse getSellingProducts(User farmer, SellStatus sellStatus, String keyword, int page,
            int size) {
        // Kiểm tra farmer
        Farmer farmerEntity = getFarmerEntity(farmer);

        // Tạo pageable từ thông tin trang và kích thước
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());

        // Tạo specification để lọc sản phẩm
        Specification<Product> spec = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Lọc theo nông dân
            predicates.add(builder.equal(root.get("farmer"), farmerEntity));

            // Chỉ lấy sản phẩm đã được duyệt bởi admin
            predicates.add(builder.equal(root.get("status"), Product.ProductStatus.approved));

            // Lọc theo trạng thái đăng bán nếu có
            if (sellStatus != null) {
                predicates.add(builder.equal(root.get("sellStatus"), sellStatus));
            } else {
                // Nếu không chỉ định, lấy tất cả trạng thái ngoại trừ draft
                predicates.add(builder.notEqual(root.get("sellStatus"), Product.SellStatus.draft));
            }

            // Tìm kiếm theo từ khóa nếu có
            if (keyword != null && !keyword.isEmpty()) {
                String likeKeyword = "%" + keyword.toLowerCase() + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("name")), likeKeyword),
                        builder.like(builder.lower(root.get("description")), likeKeyword)));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };

        // Thực hiện truy vấn với specification
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // Chuyển đổi kết quả thành response DTO
        List<ProductResponse> productResponses = productPage.getContent().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());

        return ProductListResponse.builder()
                .products(productResponses)
                .page(productPage.getNumber())
                .size(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .build();
    }

    @Override
    public Product getProductById(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));
    }

    // Helper method để lấy entity Farmer từ User
    private Farmer getFarmerEntity(User user) {
        if (user == null || user.getRole() != User.UserRole.farmer) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        return farmerRepository.findByUser(user)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy thông tin nông dân"));
    }

    // Helper methods
    private void validateFarmer(User user) {
        if (user == null || user.getRole() != User.UserRole.farmer) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Chỉ nông dân mới có quyền thực hiện hành động này");
        }
    }

    @Transactional(readOnly = true)
    private ProductResponse mapToProductResponse(Product product) {
        List<String> imageUrls = productImageRepository.findByProductId(product.getId())
                .stream()
                .map(ProductImage::getImageUrl)
                .collect(Collectors.toList());

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .originInfo(product.getOriginInfo())
                .qrCode(product.getQrCode())
                .status(product.getStatus())
                .imageUrls(imageUrls)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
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
import tch.com.identityservice.dto.request.admin.ProductActionRequest;
import tch.com.identityservice.dto.request.admin.ProductEditRequest;
import tch.com.identityservice.dto.request.admin.ProductSearchRequest;
import tch.com.identityservice.dto.request.admin.ProductSellApprovalRequest;
import tch.com.identityservice.dto.response.admin.AdminProductListResponse;
import tch.com.identityservice.dto.response.admin.AdminProductResponse;
import tch.com.identityservice.dto.response.admin.PendingSellProductListResponse;
import tch.com.identityservice.dto.response.admin.PendingSellProductResponse;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.Product.SellStatus;
import tch.com.identityservice.entity.ProductImage;
import tch.com.identityservice.entity.ProductReview;
import tch.com.identityservice.entity.SystemLog;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.NotificationRepository;
import tch.com.identityservice.repository.ProductImageRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.repository.ProductReviewRepository;
import tch.com.identityservice.repository.SystemLogRepository;
import tch.com.identityservice.service.interfaces.AdminProductService;
import tch.com.identityservice.service.interfaces.EmailService;
import tch.com.identityservice.service.interfaces.MarketplaceIntegrationService;
import tch.com.identityservice.service.interfaces.NotificationService;
import tch.com.identityservice.service.interfaces.SystemLogService;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class AdminProductServiceImpl implements AdminProductService {

        ProductRepository productRepository;
        ProductImageRepository productImageRepository;
        ProductReviewRepository productReviewRepository;
        FarmerRepository farmerRepository;
        SystemLogRepository systemLogRepository;
        EmailService emailService;
        NotificationService notificationService;
        NotificationRepository notificationRepository;
        MarketplaceIntegrationService marketplaceIntegrationService;
        SystemLogService systemLogService;

        @Override
        @Transactional(readOnly = true)
        public AdminProductListResponse getProducts(ProductSearchRequest request) {
                // Validate và thiết lập giá trị mặc định nếu cần
                int page = request.getPage() != null ? request.getPage() : 0;
                int size = request.getSize() != null ? request.getSize() : 10;

                // Tạo đối tượng Pageable cho phân trang và sắp xếp
                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));

                // Tạo các điều kiện tìm kiếm
                Specification<Product> spec = Specification.where(null);

                // Tìm kiếm theo tên sản phẩm
                if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
                        spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")),
                                        "%" + request.getKeyword().toLowerCase() + "%"));
                }

                // Tìm kiếm theo danh mục
                if (request.getCategory() != null && !request.getCategory().trim().isEmpty()) {
                        spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), request.getCategory()));
                }

                // Tìm kiếm theo trạng thái
                if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
                        try {
                                Product.ProductStatus status = Product.ProductStatus.valueOf(request.getStatus());
                                spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
                        } catch (IllegalArgumentException e) {
                                log.warn("Invalid status: {}", request.getStatus());
                        }
                }

                // Tìm kiếm theo tên nông dân
                if (request.getFarmerName() != null && !request.getFarmerName().trim().isEmpty()) {
                        spec = spec.and((root, query, cb) -> {
                                var farmerJoin = root.join("farmer");
                                var userJoin = farmerJoin.join("user");
                                return cb.like(cb.lower(userJoin.get("fullName")),
                                                "%" + request.getFarmerName().toLowerCase() + "%");
                        });
                }

                // Thực hiện truy vấn
                Page<Product> productPage = productRepository.findAll(spec, pageable);

                // Chuyển đổi kết quả sang DTO
                List<AdminProductResponse> productResponses = productPage.getContent().stream()
                                .map(this::mapToAdminProductResponse)
                                .collect(Collectors.toList());

                // Tạo response
                return AdminProductListResponse.builder()
                                .products(productResponses)
                                .page(page)
                                .size(size)
                                .totalElements(productPage.getTotalElements())
                                .totalPages(productPage.getTotalPages())
                                .build();
        }

        @Override
        public AdminProductResponse getProductDetail(Integer productId) {
                Product product = getProductById(productId);
                return mapToAdminProductResponse(product);
        }

        @Override
        @Transactional
        public AdminProductResponse reviewProduct(User admin, ProductActionRequest request) {
                // Validate admin
                validateAdmin(admin);

                // Lấy sản phẩm từ database
                Product product = getProductById(request.getProductId());

                // Lưu trạng thái trước khi thay đổi
                Product.ProductStatus previousStatus = product.getStatus();
                Product.ProductStatus newStatus;

                // Cập nhật trạng thái dựa trên request
                if ("approved".equals(request.getStatus())) {
                        newStatus = Product.ProductStatus.approved;
                } else if ("rejected".equals(request.getStatus())) {
                        newStatus = Product.ProductStatus.rejected;
                } else {
                        throw new AppException(ErrorCode.INVALID_REQUEST, "Trạng thái không hợp lệ");
                }

                product.setStatus(newStatus);
                productRepository.save(product);

                // Lưu lịch sử review
                ProductReview productReview = ProductReview.builder()
                                .product(product)
                                .admin(admin)
                                .action(newStatus == Product.ProductStatus.approved ? "approve" : "reject")
                                .reason(request.getReason())
                                .previousStatus(previousStatus.toString())
                                .newStatus(newStatus.toString())
                                .build();

                productReviewRepository.save(productReview);

                // Ghi log hệ thống
                SystemLog systemLog = SystemLog.builder()
                                .user(admin)
                                .action("REVIEW_PRODUCT")
                                .message("Admin " + admin.getFullName() + " đã " +
                                                (newStatus == Product.ProductStatus.approved ? "duyệt" : "từ chối") +
                                                " sản phẩm " + product.getName() + " của nông dân "
                                                + product.getFarmer().getUser().getFullName())
                                .logLevel("INFO")
                                .source("PRODUCT_ADMIN")
                                .timestamp(LocalDateTime.now())
                                .build();

                systemLogRepository.save(systemLog);

                // Gửi thông báo cho nông dân
                User farmer = product.getFarmer().getUser();
                String message = newStatus == Product.ProductStatus.approved
                                ? "Sản phẩm " + product.getName()
                                                + " của bạn đã được duyệt. Sản phẩm đã có thể hiển thị trên hệ thống."
                                : "Sản phẩm " + product.getName() + " của bạn đã bị từ chối với lý do: "
                                                + request.getReason();

                notificationService.sendNotification(admin, farmer, "Cập nhật trạng thái sản phẩm", message);

                try {
                        // Gửi email thông báo
                        String emailSubject = "Thông báo về sản phẩm " + product.getName();
                        emailService.sendSimpleMessage(farmer.getEmail(), emailSubject, message);
                } catch (Exception e) {
                        log.error("Failed to send email notification: {}", e.getMessage());
                        // Tiếp tục xử lý request mà không dừng lại vì lỗi email
                }

                return mapToAdminProductResponse(product);
        }

        @Override
        @Transactional
        public AdminProductResponse editProduct(User admin, Integer productId, ProductEditRequest request) {
                // Validate admin
                validateAdmin(admin);

                // Lấy sản phẩm từ database
                Product product = getProductById(productId);

                // Cập nhật thông tin sản phẩm
                product.setName(request.getName());
                product.setDescription(request.getDescription());
                product.setPrice(request.getPrice());
                product.setStock(request.getStock());
                product.setCategory(request.getCategory());
                product.setOriginInfo(request.getOriginInfo());

                // Cập nhật hình ảnh nếu có
                if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
                        // Xóa hình ảnh cũ
                        productImageRepository.deleteByProduct(product);

                        // Thêm hình ảnh mới
                        List<ProductImage> images = new ArrayList<>();
                        for (String imageUrl : request.getImageUrls()) {
                                ProductImage image = ProductImage.builder()
                                                .product(product)
                                                .imageUrl(imageUrl)
                                                .build();
                                images.add(image);
                        }
                        product.setImages(images);
                }

                productRepository.save(product);

                // Lưu lịch sử review
                ProductReview productReview = ProductReview.builder()
                                .product(product)
                                .admin(admin)
                                .action("edit")
                                .reason(request.getEditReason())
                                .previousStatus(product.getStatus().toString())
                                .newStatus(product.getStatus().toString())
                                .build();

                productReviewRepository.save(productReview);

                // Ghi log hệ thống
                SystemLog systemLog = SystemLog.builder()
                                .user(admin)
                                .action("EDIT_PRODUCT")
                                .message("Admin " + admin.getFullName() + " đã chỉnh sửa sản phẩm " +
                                                product.getName() + " của nông dân "
                                                + product.getFarmer().getUser().getFullName() +
                                                " với lý do: " + request.getEditReason())
                                .logLevel("INFO")
                                .source("PRODUCT_ADMIN")
                                .timestamp(LocalDateTime.now())
                                .build();

                systemLogRepository.save(systemLog);

                // Gửi thông báo cho nông dân
                User farmer = product.getFarmer().getUser();
                String message = "Sản phẩm " + product.getName() + " của bạn đã được Admin chỉnh sửa với lý do: " +
                                request.getEditReason();

                notificationService.sendNotification(admin, farmer, "Cập nhật thông tin sản phẩm", message);

                // Gửi email thông báo
                String emailSubject = "Thông báo về sản phẩm " + product.getName();
                emailService.sendSimpleMessage(farmer.getEmail(), emailSubject, message);

                return mapToAdminProductResponse(product);
        }

        @Override
        @Transactional
        public void deleteProduct(User admin, ProductActionRequest request) {
                // Validate admin
                validateAdmin(admin);

                // Lấy sản phẩm từ database
                Product product = getProductById(request.getProductId());

                // Lưu thông tin cần thiết trước khi xóa
                String productName = product.getName();
                User farmer = product.getFarmer().getUser();

                // Lưu lịch sử review trước khi xóa
                ProductReview productReview = ProductReview.builder()
                                .product(product)
                                .admin(admin)
                                .action("delete")
                                .reason(request.getReason())
                                .previousStatus(product.getStatus().toString())
                                .newStatus("deleted")
                                .build();

                productReviewRepository.save(productReview);

                // Ghi log hệ thống
                SystemLog systemLog = SystemLog.builder()
                                .user(admin)
                                .action("DELETE_PRODUCT")
                                .message("Admin " + admin.getFullName() + " đã xóa sản phẩm " +
                                                productName + " của nông dân " + farmer.getFullName() +
                                                " với lý do: " + request.getReason())
                                .logLevel("INFO")
                                .source("PRODUCT_ADMIN")
                                .timestamp(LocalDateTime.now())
                                .build();

                systemLogRepository.save(systemLog);

                // Gửi thông báo cho nông dân
                String message = "Sản phẩm " + productName + " của bạn đã bị xóa khỏi hệ thống với lý do: " +
                                request.getReason();

                notificationService.sendNotification(admin, farmer, "Sản phẩm đã bị xóa", message);

                // Gửi email thông báo
                String emailSubject = "Thông báo về sản phẩm " + productName;
                emailService.sendSimpleMessage(farmer.getEmail(), emailSubject, message);

                // Xóa sản phẩm (có thể cập nhật trạng thái deleted thay vì xóa thực sự)
                productRepository.delete(product);
        }

        @Override
        @Transactional
        public AdminProductResponse verifyProductOrigin(User admin, Integer productId, boolean isVerified,
                        String notes) {
                // Validate admin
                validateAdmin(admin);

                // Lấy sản phẩm từ database
                Product product = getProductById(productId);

                // Lưu lịch sử kiểm tra nguồn gốc
                ProductReview productReview = ProductReview.builder()
                                .product(product)
                                .admin(admin)
                                .action("verify_origin")
                                .reason("Kiểm tra nguồn gốc sản phẩm")
                                .previousStatus(product.getStatus().toString())
                                .newStatus(product.getStatus().toString())
                                .isOriginVerified(isVerified)
                                .verificationNotes(notes)
                                .build();

                productReviewRepository.save(productReview);

                // Ghi log hệ thống
                SystemLog systemLog = SystemLog.builder()
                                .user(admin)
                                .action("VERIFY_PRODUCT_ORIGIN")
                                .message("Admin " + admin.getFullName() + " đã kiểm tra nguồn gốc sản phẩm " +
                                                product.getName() + " của nông dân "
                                                + product.getFarmer().getUser().getFullName() +
                                                ". Kết quả: " + (isVerified ? "Đã xác minh" : "Chưa xác minh") +
                                                ". Ghi chú: " + notes)
                                .logLevel("INFO")
                                .source("PRODUCT_ADMIN")
                                .timestamp(LocalDateTime.now())
                                .build();

                systemLogRepository.save(systemLog);

                // Gửi thông báo cho nông dân nếu cần
                if (!isVerified) {
                        User farmer = product.getFarmer().getUser();
                        String message = "Thông tin nguồn gốc sản phẩm " + product.getName() +
                                        " của bạn cần được bổ sung/làm rõ: " + notes;

                        notificationService.sendNotification(admin, farmer, "Yêu cầu xác minh nguồn gốc sản phẩm",
                                        message);

                        // Gửi email thông báo
                        String emailSubject = "Yêu cầu xác minh nguồn gốc sản phẩm " + product.getName();
                        emailService.sendSimpleMessage(farmer.getEmail(), emailSubject, message);
                }

                return mapToAdminProductResponse(product);
        }

        @Override
        public PendingSellProductListResponse getPendingSellProducts(String keyword, String category, int page,
                        int size) {
                // Kiểm tra quyền admin đã được xử lý ở controller

                // Tạo pageable từ thông tin trang và kích thước
                Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());

                // Tạo specification để lọc sản phẩm
                Specification<Product> spec = (root, query, builder) -> {
                        List<Predicate> predicates = new ArrayList<>();

                        // Chỉ lấy sản phẩm đã được duyệt và đang chờ duyệt đăng bán
                        predicates.add(builder.equal(root.get("status"), Product.ProductStatus.approved));
                        predicates.add(builder.equal(root.get("sellStatus"), Product.SellStatus.pending));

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

                // Chuyển đổi kết quả thành response
                List<PendingSellProductResponse> productResponses = productPage.getContent().stream()
                                .map(this::mapToPendingSellProductResponse)
                                .collect(Collectors.toList());

                return PendingSellProductListResponse.builder()
                                .products(productResponses)
                                .totalPages(productPage.getTotalPages())
                                .totalElements(productPage.getTotalElements())
                                .page(productPage.getNumber())
                                .size(productPage.getSize())
                                .build();
        }

        @Override
        public PendingSellProductResponse getPendingSellProductDetail(Integer productId) {
                // Tìm sản phẩm theo ID
                Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND,
                                                "Không tìm thấy sản phẩm"));

                // Kiểm tra sản phẩm có phải đang chờ duyệt đăng bán không
                if (product.getStatus() != Product.ProductStatus.approved ||
                                product.getSellStatus() != Product.SellStatus.pending) {
                        throw new AppException(ErrorCode.INVALID_REQUEST,
                                        "Sản phẩm không phải đang chờ duyệt đăng bán");
                }

                return mapToPendingSellProductResponse(product);
        }

        @Override
        @Transactional
        public PendingSellProductResponse reviewSellRequest(User admin, ProductSellApprovalRequest request) {
                // Tìm sản phẩm theo ID
                Product product = productRepository.findById(request.getProductId())
                                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND,
                                                "Không tìm thấy sản phẩm"));

                // Kiểm tra sản phẩm có phải đang chờ duyệt đăng bán không
                if (product.getStatus() != Product.ProductStatus.approved ||
                                product.getSellStatus() != Product.SellStatus.pending) {
                        throw new AppException(ErrorCode.INVALID_REQUEST,
                                        "Sản phẩm không phải đang chờ duyệt đăng bán");
                }

                // Cập nhật trạng thái đăng bán
                product.setSellStatus(request.getSellStatus());

                // Nếu từ chối, lưu lý do từ chối
                if (request.getSellStatus() == Product.SellStatus.rejected && request.getRejectionReason() != null) {
                        product.setRejectionReason(request.getRejectionReason());
                }

                // Lưu sản phẩm
                product = productRepository.save(product);

                // Ghi log hệ thống
                systemLogService.logAdminAction("Duyệt đăng bán sản phẩm",
                                String.format("Admin %s đã %s đăng bán sản phẩm %s",
                                                admin.getUsername(),
                                                request.getSellStatus() == Product.SellStatus.approved ? "duyệt"
                                                                : "từ chối",
                                                product.getName()));

                // Tạo thông báo cho nông dân
                Notification notification = Notification.builder()
                                .user(product.getFarmer().getUser())
                                .title("Kết quả duyệt đăng bán sản phẩm")
                                .content(String.format("Sản phẩm %s đã được %s đăng bán",
                                                product.getName(),
                                                request.getSellStatus() == Product.SellStatus.approved ? "duyệt"
                                                                : "từ chối"))
                                .type(Notification.NotificationType.product_sell_review)
                                .build();
                notificationRepository.save(notification);

                return mapToPendingSellProductResponse(product);
        }

        // Helper method để chuyển đổi Product sang PendingSellProductResponse
        private PendingSellProductResponse mapToPendingSellProductResponse(Product product) {
                List<String> imageUrls = product.getImages().stream()
                                .map(ProductImage::getImageUrl)
                                .collect(Collectors.toList());

                String farmerName = product.getFarmer().getUser() != null ? product.getFarmer().getUser().getFullName()
                                : "";
                String farmerEmail = product.getFarmer().getUser() != null ? product.getFarmer().getUser().getEmail()
                                : "";

                return PendingSellProductResponse.builder()
                                .id(product.getId())
                                .name(product.getName())
                                .description(product.getDescription())
                                .price(product.getPrice())
                                .stock(product.getStock())
                                .category(product.getCategory())
                                .originInfo(product.getOriginInfo())
                                .imageUrls(imageUrls)
                                .farmerName(farmerName)
                                .farmerEmail(farmerEmail)
                                .sellStatus(product.getSellStatus())
                                .createdAt(product.getCreatedAt())
                                .updatedAt(product.getUpdatedAt())
                                .build();
        }

        // Phương thức hỗ trợ chuyển đổi Entity -> DTO
        private AdminProductResponse mapToAdminProductResponse(Product product) {
                // Load images trong cùng transaction
                product.getImages().size(); // Force load images collection

                // Lấy thông tin review gần nhất
                ProductReview latestReview = productReviewRepository.findFirstByProductOrderByReviewDateDesc(product)
                                .orElse(null);

                return AdminProductResponse.builder()
                                .id(product.getId())
                                .name(product.getName())
                                .description(product.getDescription())
                                .price(product.getPrice())
                                .stock(product.getStock())
                                .category(product.getCategory())
                                .originInfo(product.getOriginInfo())
                                .qrCode(product.getQrCode())
                                .status(product.getStatus())
                                .imageUrls(product.getImages().stream()
                                                .map(ProductImage::getImageUrl)
                                                .collect(Collectors.toList()))
                                .createdAt(product.getCreatedAt())
                                .updatedAt(product.getUpdatedAt())
                                .farmerId(product.getFarmer().getId())
                                .farmerName(product.getFarmer().getUser().getFullName())
                                .farmerEmail(product.getFarmer().getUser().getEmail())
                                .farmerPhone(product.getFarmer().getUser().getPhone())
                                .reviewReason(latestReview != null ? latestReview.getReason() : null)
                                .reviewDate(latestReview != null ? latestReview.getReviewDate() : null)
                                .reviewedBy(latestReview != null ? latestReview.getAdmin().getFullName() : null)
                                .build();
        }

        // Phương thức hỗ trợ lấy sản phẩm theo ID
        private Product getProductById(Integer productId) {
                return productRepository.findById(productId)
                                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND,
                                                "Không tìm thấy sản phẩm với ID " + productId));
        }

        // Phương thức kiểm tra quyền admin
        private void validateAdmin(User user) {
                if (user == null) {
                        throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn cần đăng nhập để thực hiện hành động này");
                }

                // Kiểm tra role enum
                if (user.getRole() != User.UserRole.admin) {
                        throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền thực hiện hành động này");
                }
        }
}
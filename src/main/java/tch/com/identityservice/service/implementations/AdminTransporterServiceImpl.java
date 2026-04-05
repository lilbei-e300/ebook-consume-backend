package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.admin.TransporterAllocationRequest;
import tch.com.identityservice.dto.request.admin.TransporterFilterRequest;
import tch.com.identityservice.dto.request.admin.TransporterReviewRequest;
import tch.com.identityservice.dto.request.admin.TransporterUpdateRequest;
import tch.com.identityservice.dto.response.admin.OrderDeliveryStatusResponse;
import tch.com.identityservice.dto.response.admin.TransporterDetailResponse;
import tch.com.identityservice.dto.response.admin.TransporterListResponse;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.*;
import tch.com.identityservice.service.interfaces.AdminTransporterService;
import tch.com.identityservice.service.interfaces.SystemLogService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class AdminTransporterServiceImpl implements AdminTransporterService {

        TransporterRepository transporterRepository;
        OrderRepository orderRepository;
        UserRepository userRepository;
        TransportUpdateRepository transportUpdateRepository;
        TransporterReviewRepository transporterReviewRepository;
        SystemLogService systemLogService;

        @Override
        public TransporterListResponse getTransporters(TransporterFilterRequest filterRequest) {
                // Tạo đối tượng Pageable cho phân trang và sắp xếp
                int page = filterRequest.getPage() != null ? filterRequest.getPage() : 0;
                int size = filterRequest.getSize() != null ? filterRequest.getSize() : 10;

                String sortBy = filterRequest.getSortBy() != null ? filterRequest.getSortBy() : "companyName";
                String sortDir = filterRequest.getSortDirection() != null ? filterRequest.getSortDirection() : "asc";
                Sort sort = sortDir.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();

                Pageable pageable = PageRequest.of(page, size, sort);

                // Lọc danh sách đơn vị vận chuyển theo các điều kiện
                Page<Transporter> transporterPage = transporterRepository.findByFilters(
                                filterRequest.getCompanyName(),
                                filterRequest.getServiceArea(),
                                filterRequest.getStatus(),
                                filterRequest.getMinOrdersCompleted(),
                                pageable);

                // Ghi log hệ thống
                systemLogService.logAdminAction("Tìm kiếm danh sách đơn vị vận chuyển",
                                "Bộ lọc: " + filterRequest.toString());

                // Chuyển đổi dữ liệu từ Entity sang DTO
                List<TransporterListResponse.TransporterSummary> transporterSummaries = transporterPage.getContent()
                                .stream()
                                .map(this::convertToTransporterSummary)
                                .collect(Collectors.toList());

                // Tạo response với thông tin phân trang
                return TransporterListResponse.builder()
                                .transporters(transporterSummaries)
                                .totalElements(transporterPage.getTotalElements())
                                .totalPages(transporterPage.getTotalPages())
                                .currentPage(transporterPage.getNumber())
                                .build();
        }

        @Override
        public TransporterDetailResponse getTransporterDetail(Integer transporterId) {
                // Tìm đơn vị vận chuyển theo ID
                Transporter transporter = transporterRepository.findById(transporterId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn vị vận chuyển với ID: " + transporterId));

                // Ghi log hệ thống
                systemLogService.logAdminAction("Xem chi tiết đơn vị vận chuyển",
                                "ID: " + transporterId + ", Tên công ty: " + transporter.getCompanyName());

                // Lấy chi tiết đơn hàng gần đây
                List<Order> recentOrders = orderRepository.findTop5ByTransporterIdOrderByCreatedAtDesc(transporterId,
                                PageRequest.of(0, 5));

                // Lấy đánh giá gần đây
                List<TransporterReview> recentReviews = transporterReviewRepository
                                .findByTransporterId(transporterId, PageRequest.of(0, 5)).getContent();

                // Tính toán các chỉ số hiệu suất
                BigDecimal onTimeDeliveryRate = calculateOnTimeDeliveryRate(transporterId);
                BigDecimal averageDeliveryTime = calculateAverageDeliveryTime(transporterId);
                BigDecimal cancellationRate = calculateCancellationRate(transporterId);

                Long activeOrdersCount = transporterRepository.countActiveOrdersByTransporterId(transporterId);

                // Tạo đối tượng PerformanceMetrics
                TransporterDetailResponse.PerformanceMetrics performanceMetrics = TransporterDetailResponse.PerformanceMetrics
                                .builder()
                                .onTimeDeliveryRate(onTimeDeliveryRate)
                                .averageDeliveryTime(averageDeliveryTime)
                                .cancellationRate(cancellationRate)
                                .customerSatisfactionScore(
                                                transporterReviewRepository
                                                                .calculateAverageRatingByTransporterId(transporterId))
                                .problemResolutionScore(transporterReviewRepository
                                                .calculateAverageProblemResolutionRatingByTransporterId(transporterId))
                                .activeOrdersCount(activeOrdersCount.intValue())
                                .build();

                // Chuyển đổi dữ liệu sang DTO
                List<TransporterDetailResponse.TransporterOrderSummary> orderSummaries = recentOrders.stream()
                                .map(this::convertToOrderSummary)
                                .collect(Collectors.toList());

                List<TransporterDetailResponse.TransporterReviewSummary> reviewSummaries = recentReviews.stream()
                                .map(this::convertToReviewSummary)
                                .collect(Collectors.toList());

                // Tạo response
                return TransporterDetailResponse.builder()
                                .id(transporter.getId())
                                .companyName(transporter.getCompanyName())
                                .contactInfo(transporter.getContactInfo())
                                .serviceArea(transporter.getServiceArea())
                                .vehicleType(transporter.getVehicleType())
                                .vehicleCapacity(transporter.getVehicleCapacity())
                                .rating(transporter.getRating())
                                .totalOrdersCompleted(transporter.getTotalOrdersCompleted())
                                .totalOrdersAssigned(transporter.getOrders().size())
                                .totalOrdersCancelled(transporter.getTotalOrdersCancelled())
                                .status(transporter.getStatus().name())
                                .email(transporter.getUser().getEmail())
                                .phone(transporter.getUser().getPhone())
                                .registeredAt(transporter.getUser().getCreatedAt())
                                .recentOrders(orderSummaries)
                                .recentReviews(reviewSummaries)
                                .performanceMetrics(performanceMetrics)
                                .build();
        }

        @Override
        @Transactional
        public TransporterDetailResponse updateTransporter(TransporterUpdateRequest updateRequest) {
                // Tìm đơn vị vận chuyển theo ID
                Transporter transporter = transporterRepository.findById(updateRequest.getTransporterId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn vị vận chuyển với ID: "
                                                                + updateRequest.getTransporterId()));

                // Cập nhật thông tin
                if (updateRequest.getCompanyName() != null) {
                        transporter.setCompanyName(updateRequest.getCompanyName());
                }

                if (updateRequest.getContactInfo() != null) {
                        transporter.setContactInfo(updateRequest.getContactInfo());
                }

                if (updateRequest.getServiceArea() != null) {
                        transporter.setServiceArea(updateRequest.getServiceArea());
                }

                if (updateRequest.getVehicleType() != null) {
                        transporter.setVehicleType(updateRequest.getVehicleType());
                }

                if (updateRequest.getVehicleCapacity() != null) {
                        transporter.setVehicleCapacity(updateRequest.getVehicleCapacity());
                }

                if (updateRequest.getStatus() != null) {
                        transporter.setStatus(updateRequest.getStatus());
                }

                // Lưu thông tin đã cập nhật
                Transporter updatedTransporter = transporterRepository.save(transporter);

                // Ghi log hệ thống
                systemLogService.logAdminAction("Cập nhật thông tin đơn vị vận chuyển",
                                "ID: " + updatedTransporter.getId() + ", Tên công ty: "
                                                + updatedTransporter.getCompanyName());

                // Trả về thông tin chi tiết đã cập nhật
                return getTransporterDetail(updatedTransporter.getId());
        }

        @Override
        @Transactional
        public TransporterDetailResponse allocateOrderToTransporter(TransporterAllocationRequest allocationRequest) {
                // Tìm đơn hàng theo ID
                Order order = orderRepository.findById(allocationRequest.getOrderId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với ID: " + allocationRequest.getOrderId()));

                // Tìm đơn vị vận chuyển theo ID
                Transporter transporter = transporterRepository.findById(allocationRequest.getTransporterId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn vị vận chuyển với ID: "
                                                                + allocationRequest.getTransporterId()));

                // Kiểm tra trạng thái đơn hàng
                if (order.getStatus() != Order.OrderStatus.confirmed) {
                        throw new IllegalStateException("Đơn hàng phải ở trạng thái đã xác nhận để có thể phân bổ");
                }

                // Kiểm tra trạng thái đơn vị vận chuyển
                if (transporter.getStatus() != Transporter.TransporterStatus.active) {
                        throw new IllegalStateException(
                                        "Đơn vị vận chuyển phải ở trạng thái hoạt động để nhận đơn hàng");
                }

                // Phân bổ đơn hàng cho đơn vị vận chuyển
                order.setTransporter(transporter);
                order.setStatus(Order.OrderStatus.shipping);

                // Tạo bản ghi cập nhật vận chuyển
                TransportationUpdate transportUpdate = TransportationUpdate.builder()
                                .order(order)
                                .transporter(transporter)
                                .status(TransportationUpdate.TransportStatus.shipping)
                                .build();

                // Lưu thông tin
                orderRepository.save(order);
                transportUpdateRepository.save(transportUpdate);

                // Ghi log hệ thống
                systemLogService.logAdminAction("Phân bổ đơn hàng",
                                "Đơn hàng ID: " + order.getId() + " được phân bổ cho đơn vị vận chuyển: "
                                                + transporter.getCompanyName());

                return getTransporterDetail(transporter.getId());
        }

        @Override
        @Transactional
        public Long reviewTransporter(TransporterReviewRequest reviewRequest) {
                // Tìm đơn vị vận chuyển theo ID
                Transporter transporter = transporterRepository.findById(reviewRequest.getTransporterId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn vị vận chuyển với ID: "
                                                                + reviewRequest.getTransporterId()));

                // Tìm người dùng admin hiện tại
                String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
                User admin = userRepository.findByEmail(adminUsername)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy tài khoản admin: " + adminUsername));

                // Kiểm tra đơn hàng nếu có
                Order order = null;
                if (reviewRequest.getOrderId() != null) {
                        order = orderRepository.findById(reviewRequest.getOrderId())
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Không tìm thấy đơn hàng với ID: "
                                                                        + reviewRequest.getOrderId()));
                }

                // Tạo đánh giá mới
                TransporterReview review = TransporterReview.builder()
                                .transporter(transporter)
                                .admin(admin)
                                .order(order)
                                .rating(reviewRequest.getRating())
                                .comment(reviewRequest.getComment())
                                .deliverySpeedRating(reviewRequest.getDeliverySpeedRating())
                                .reliabilityRating(reviewRequest.getReliabilityRating())
                                .communicationRating(reviewRequest.getCommunicationRating())
                                .problemResolutionRating(reviewRequest.getProblemResolutionRating())
                                .status(TransporterReview.ReviewStatus.active)
                                .build();

                // Lưu đánh giá
                TransporterReview savedReview = transporterReviewRepository.save(review);

                // Cập nhật điểm đánh giá trung bình của đơn vị vận chuyển
                updateTransporterRating(transporter.getId());

                // Ghi log hệ thống
                systemLogService.logAdminAction("Đánh giá đơn vị vận chuyển",
                                "Admin: " + admin.getEmail() + " đã đánh giá đơn vị vận chuyển: "
                                                + transporter.getCompanyName() +
                                                " với điểm: " + reviewRequest.getRating());

                return savedReview.getId();
        }

        @Override
        public OrderDeliveryStatusResponse getOrderDeliveryStatus(Integer orderId) {
                // Tìm đơn hàng theo ID
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn hàng với ID: " + orderId));

                // Tìm cập nhật vận chuyển cho đơn hàng
                List<TransportationUpdate> transportUpdates = transportUpdateRepository
                                .findByOrderIdOrderByUpdateTimeDesc(orderId);

                // Tìm vấn đề giao hàng nếu có
                List<TransportationUpdate> deliveryIssues = transportUpdates.stream()
                                .filter(update -> update
                                                .getStatus() == TransportationUpdate.TransportStatus.issue_reported)
                                .collect(Collectors.toList());

                // Ghi log hệ thống
                systemLogService.logAdminAction("Xem trạng thái giao hàng",
                                "Admin đã xem trạng thái giao hàng của đơn hàng ID: " + orderId);

                // Tạo danh sách cập nhật giao hàng
                List<OrderDeliveryStatusResponse.DeliveryUpdate> deliveryUpdates = transportUpdates.stream()
                                .map(update -> OrderDeliveryStatusResponse.DeliveryUpdate.builder()
                                                .updateId(update.getId())
                                                .status(update.getStatus().name())
                                                .updateTime(update.getUpdateTime())
                                                .description("Cập nhật trạng thái giao hàng: "
                                                                + update.getStatus().name())
                                                .build())
                                .collect(Collectors.toList());

                // Tạo danh sách vấn đề giao hàng
                List<OrderDeliveryStatusResponse.DeliveryIssue> issues = deliveryIssues.stream()
                                .map(issue -> {
                                        List<String> issueImages = new ArrayList<>();
                                        if (issue.getIssueImages() != null && !issue.getIssueImages().isEmpty()) {
                                                issueImages = List.of(issue.getIssueImages().split(","));
                                        }

                                        return OrderDeliveryStatusResponse.DeliveryIssue.builder()
                                                        .issueId(issue.getId())
                                                        .issueDescription(issue.getIssueDescription())
                                                        .reportedTime(issue.getUpdateTime())
                                                        .status("Đã báo cáo")
                                                        .issueImages(issueImages)
                                                        .build();
                                })
                                .collect(Collectors.toList());

                // Xác định ngày giao hàng thực tế
                LocalDateTime actualDeliveryDate = transportUpdates.stream()
                                .filter(update -> update.getStatus() == TransportationUpdate.TransportStatus.delivered)
                                .map(TransportationUpdate::getUpdateTime)
                                .findFirst()
                                .orElse(null);

                // Tạo response
                return OrderDeliveryStatusResponse.builder()
                                .orderId(order.getId())
                                .orderStatus(order.getStatus().name())
                                .orderDate(order.getCreatedAt())
                                .totalAmount(order.getTotalAmount())
                                .consumerName(order.getConsumer().getFullName())
                                .consumerPhone(order.getPhone())
                                .shippingAddress(order.getShippingAddress())
                                .transporterCompany(
                                                order.getTransporter() != null ? order.getTransporter().getCompanyName()
                                                                : null)
                                .transporterId(order.getTransporter() != null ? order.getTransporter().getId() : null)
                                .transporterContact(
                                                order.getTransporter() != null ? order.getTransporter().getContactInfo()
                                                                : null)
                                .estimatedDeliveryDate(null) // Cần bổ sung thêm trường này trong entity Order
                                .actualDeliveryDate(actualDeliveryDate)
                                .deliveryUpdates(deliveryUpdates)
                                .deliveryIssues(issues)
                                .build();
        }

        @Override
        public List<OrderDeliveryStatusResponse> getTransporterDeliveryHistory(Integer transporterId, int page,
                        int size) {
                // Tìm đơn vị vận chuyển theo ID
                Transporter transporter = transporterRepository.findById(transporterId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Không tìm thấy đơn vị vận chuyển với ID: " + transporterId));

                // Lấy lịch sử đơn hàng của đơn vị vận chuyển
                Page<Order> orderHistory = orderRepository.findByTransporterIdOrderByCreatedAtDesc(
                                transporterId, PageRequest.of(page, size));

                // Ghi log hệ thống
                systemLogService.logAdminAction("Xem lịch sử giao hàng",
                                "Admin đã xem lịch sử giao hàng của đơn vị vận chuyển: "
                                                + transporter.getCompanyName());

                // Chuyển đổi dữ liệu sang DTO
                return orderHistory.getContent().stream()
                                .map(order -> getOrderDeliveryStatus(order.getId()))
                                .collect(Collectors.toList());
        }

        @Override
        public List<TransporterListResponse.TransporterSummary> getTopRatedTransporters(int limit) {
                // Lấy danh sách đơn vị vận chuyển có xếp hạng cao nhất
                Page<Transporter> topTransporters = transporterRepository.findTopRatedTransporters(
                                Transporter.TransporterStatus.active,
                                PageRequest.of(0, limit, Sort.by("rating").descending()));

                // Ghi log hệ thống
                systemLogService.logAdminAction("Xem danh sách đơn vị vận chuyển xếp hạng cao",
                                "Admin đã xem danh sách " + limit + " đơn vị vận chuyển có xếp hạng cao nhất");

                // Chuyển đổi dữ liệu sang DTO
                return topTransporters.getContent().stream()
                                .map(this::convertToTransporterSummary)
                                .collect(Collectors.toList());
        }

        @Override
        public List<TransporterListResponse.TransporterSummary> getAvailableTransportersByArea(String serviceArea) {
                // Lấy danh sách đơn vị vận chuyển khả dụng trong khu vực
                List<Transporter> availableTransporters = new ArrayList<>();
                if (serviceArea != null && !serviceArea.isEmpty()) {
                        availableTransporters = transporterRepository
                                        .findAvailableTransportersByServiceArea(serviceArea,
                                                        Transporter.TransporterStatus.active);
                }

                // Ghi log hệ thống
                systemLogService.logAdminAction("Tìm đơn vị vận chuyển khả dụng",
                                "Admin đã tìm đơn vị vận chuyển khả dụng trong khu vực: "
                                                + (serviceArea != null ? serviceArea : "Tất cả"));

                // Chuyển đổi dữ liệu sang DTO
                return availableTransporters.stream()
                                .map(this::convertToTransporterSummary)
                                .collect(Collectors.toList());
        }

        // Helper methods

        private TransporterListResponse.TransporterSummary convertToTransporterSummary(Transporter transporter) {
                return TransporterListResponse.TransporterSummary.builder()
                                .id(transporter.getId())
                                .companyName(transporter.getCompanyName())
                                .contactInfo(transporter.getContactInfo())
                                .serviceArea(transporter.getServiceArea())
                                .vehicleType(transporter.getVehicleType())
                                .vehicleCapacity(transporter.getVehicleCapacity())
                                .rating(transporter.getRating())
                                .totalOrdersCompleted(transporter.getTotalOrdersCompleted())
                                .totalOrdersAssigned(transporter.getOrders().size())
                                .totalOrdersCancelled(transporter.getTotalOrdersCancelled())
                                .status(transporter.getStatus().name())
                                .email(transporter.getUser().getEmail())
                                .phone(transporter.getUser().getPhone())
                                .build();
        }

        private TransporterDetailResponse.TransporterOrderSummary convertToOrderSummary(Order order) {
                return TransporterDetailResponse.TransporterOrderSummary.builder()
                                .orderId(order.getId())
                                .orderStatus(order.getStatus().name())
                                .orderDate(order.getCreatedAt())
                                .deliveryDate(getDeliveryDate(order.getId()))
                                .consumerName(order.getConsumer().getFullName())
                                .shippingAddress(order.getShippingAddress())
                                .orderAmount(order.getTotalAmount())
                                .build();
        }

        private TransporterDetailResponse.TransporterReviewSummary convertToReviewSummary(TransporterReview review) {
                return TransporterDetailResponse.TransporterReviewSummary.builder()
                                .reviewId(review.getId())
                                .rating(review.getRating())
                                .comment(review.getComment())
                                .reviewDate(review.getCreatedAt())
                                .adminName(review.getAdmin().getFullName())
                                .build();
        }

        private LocalDateTime getDeliveryDate(Integer orderId) {
                return transportUpdateRepository
                                .findByOrderIdAndStatus(orderId, TransportationUpdate.TransportStatus.delivered)
                                .map(TransportationUpdate::getUpdateTime)
                                .orElse(null);
        }

        private void updateTransporterRating(Integer transporterId) {
                BigDecimal averageRating = transporterReviewRepository
                                .calculateAverageRatingByTransporterId(transporterId);
                if (averageRating != null) {
                        Transporter transporter = transporterRepository.findById(transporterId).orElse(null);
                        if (transporter != null) {
                                transporter.setRating(averageRating);
                                transporterRepository.save(transporter);
                        }
                }
        }

        private BigDecimal calculateOnTimeDeliveryRate(Integer transporterId) {
                // Thực hiện tính toán tỷ lệ giao hàng đúng hạn
                // Đây là giá trị ví dụ, cần thực hiện tính toán thực tế
                return new BigDecimal("85.5");
        }

        private BigDecimal calculateAverageDeliveryTime(Integer transporterId) {
                // Thực hiện tính toán thời gian giao hàng trung bình
                // Đây là giá trị ví dụ, cần thực hiện tính toán thực tế
                return new BigDecimal("2.5");
        }

        private BigDecimal calculateCancellationRate(Integer transporterId) {
                // Thực hiện tính toán tỷ lệ hủy đơn
                // Đây là giá trị ví dụ, cần thực hiện tính toán thực tế
                return new BigDecimal("3.2");
        }
}
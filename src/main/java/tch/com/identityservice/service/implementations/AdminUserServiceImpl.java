package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.admin.UserSearchRequest;
import tch.com.identityservice.dto.request.admin.UserStatusUpdateRequest;
import tch.com.identityservice.dto.request.admin.UserUpdateRequest;
import tch.com.identityservice.dto.response.admin.UserDetailResponse;
import tch.com.identityservice.dto.response.admin.UserListResponse;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.SystemLog;
import tch.com.identityservice.entity.Transporter;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.SystemLogRepository;
import tch.com.identityservice.repository.TransporterRepository;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.service.interfaces.AdminUserService;
import tch.com.identityservice.service.interfaces.EmailService;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    UserRepository userRepository;
    FarmerRepository farmerRepository;
    TransporterRepository transporterRepository;
    SystemLogRepository systemLogRepository;
    EmailService emailService;
    NotificationRepository notificationRepository;

    @Override
    public UserListResponse getUsers(UserSearchRequest request) {
        try {
            // Tạo đối tượng Pageable cho phân trang và sắp xếp
            Sort sort = Sort.by(
                    request.getSortDirection().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                    request.getSortBy());

            Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

            // Thực hiện tìm kiếm với các điều kiện
            Page<User> userPage = userRepository.findBySearchCriteria(
                    request.getKeyword(),
                    request.getRole(),
                    request.getStatus(),
                    pageable);

            // Chuyển đổi kết quả sang DTO
            List<UserListResponse.UserItem> userItems = userPage.getContent().stream()
                    .map(this::mapToUserItem)
                    .collect(Collectors.toList());

            // Tạo response
            return UserListResponse.builder()
                    .users(userItems)
                    .page(userPage.getNumber())
                    .size(userPage.getSize())
                    .totalElements(userPage.getTotalElements())
                    .totalPages(userPage.getTotalPages())
                    .build();
        } catch (Exception e) {
            // Log lỗi
            log.error("Error in getUsers: ", e);
            throw e;
        }
    }

    @Override
    public UserDetailResponse getUserDetail(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXISTS));

        UserDetailResponse response = mapToUserDetailResponse(user);

        // Lấy thông tin bổ sung dựa trên vai trò
        if (user.getRole() == User.UserRole.farmer) {
            Optional<Farmer> farmerOpt = farmerRepository.findById(userId);
            farmerOpt.ifPresent(farmer -> {
                UserDetailResponse.FarmerInfo farmerInfo = UserDetailResponse.FarmerInfo.builder()
                        .farmName(farmer.getFarmName())
                        .farmAddress(farmer.getFarmAddress())
                        .certification(farmer.getCertification())
                        .bio(farmer.getBio())
                        .build();
                response.setFarmerInfo(farmerInfo);
            });
        } else if (user.getRole() == User.UserRole.transporter) {
            Optional<Transporter> transporterOpt = transporterRepository.findById(userId);
            transporterOpt.ifPresent(transporter -> {
                UserDetailResponse.TransporterInfo transporterInfo = UserDetailResponse.TransporterInfo.builder()
                        .companyName(transporter.getCompanyName())
                        .contactInfo(transporter.getContactInfo())
                        .status(transporter.getStatus().toString())
                        .build();
                response.setTransporterInfo(transporterInfo);
            });
        }

        // Lấy hoạt động gần đây
        List<SystemLog> recentLogs = systemLogRepository.findTop10ByUserOrderByTimestampDesc(user);
        List<UserDetailResponse.UserActivityLog> activityLogs = recentLogs.stream()
                .map(log -> UserDetailResponse.UserActivityLog.builder()
                        .action(log.getAction())
                        .details(log.getMessage())
                        .timestamp(log.getTimestamp())
                        .build())
                .collect(Collectors.toList());

        response.setRecentActivities(activityLogs);

        return response;
    }

    @Override
    @Transactional
    public void updateUserStatus(Integer userId, User.AccountStatus newStatus, User admin) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXISTS));

        User.AccountStatus oldStatus = user.getStatus();
        user.setStatus(newStatus);
        userRepository.save(user);

        // Ghi log
        String action = determineStatusChangeAction(oldStatus, newStatus);
        SystemLog systemLog = SystemLog.builder()
                .user(admin)
                .action(action)
                .message("Admin " + admin.getFullName() + " đã " +
                        (newStatus == User.AccountStatus.active ? "duyệt"
                                : newStatus == User.AccountStatus.locked ? "khóa" : "thay đổi trạng thái")
                        +
                        " tài khoản của " + user.getFullName())
                .logLevel("INFO")
                .source("USER_ADMIN")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        // Gửi thông báo cho người dùng
        Notification notification = Notification.builder()
                .user(user)
                .title("Cập nhật trạng thái tài khoản")
                .content("Tài khoản của bạn đã được " +
                        (newStatus == User.AccountStatus.active ? "duyệt"
                                : newStatus == User.AccountStatus.locked ? "khóa" : "thay đổi trạng thái"))
                .type(Notification.NotificationType.system)
                .build();

        notificationRepository.save(notification);

        // Gửi email thông báo
        try {
            String emailSubject = "Thông báo về tài khoản của bạn";
            String emailContent = "Xin chào " + user.getFullName() + ",\n\n" +
                    "Tài khoản của bạn đã được " +
                    (newStatus == User.AccountStatus.active ? "duyệt"
                            : newStatus == User.AccountStatus.locked ? "khóa" : "thay đổi trạng thái")
                    +
                    ".\n\n" +
                    "Trân trọng,\nĐội ngũ hỗ trợ";

            emailService.sendSimpleMessage(user.getEmail(), emailSubject, emailContent);
        } catch (Exception e) {
            log.error("Error sending email notification: {}", e.getMessage());
            // Không throw exception để không ảnh hưởng đến luồng xử lý chính
        }
    }

    @Override
    @Transactional
    public void updateUserInfo(UserUpdateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXISTS));

        // Cập nhật thông tin
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            // Kiểm tra email mới có trùng không
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }

        userRepository.save(user);

        // Ghi log
        SystemLog systemLog = SystemLog.builder()
                .user(user)
                .action("USER_UPDATED")
                .message("Admin đã cập nhật thông tin người dùng")
                .logLevel("INFO")
                .source("USER_ADMIN")
                .timestamp(LocalDateTime.now())
                .build();

        systemLogRepository.save(systemLog);

        log.info("Đã cập nhật thông tin người dùng: {}", user.getUsername());
    }

    @Override
    public boolean isAdmin(User user) {
        return user != null && user.getRole() == User.UserRole.admin;
    }

    // Helper methods
    private UserListResponse.UserItem mapToUserItem(User user) {
        return UserListResponse.UserItem.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus() != null ? user.getStatus() : User.AccountStatus.active)
                .createdAt(user.getCreatedAt())
                .build();
    }

    private UserDetailResponse mapToUserDetailResponse(User user) {
        return UserDetailResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private String determineStatusChangeAction(User.AccountStatus oldStatus, User.AccountStatus newStatus) {
        if (oldStatus == User.AccountStatus.pending && newStatus == User.AccountStatus.active) {
            return "ACCOUNT_APPROVED";
        } else if (newStatus == User.AccountStatus.locked) {
            return "ACCOUNT_LOCKED";
        } else if (oldStatus == User.AccountStatus.locked && newStatus == User.AccountStatus.active) {
            return "ACCOUNT_UNLOCKED";
        } else {
            return "STATUS_CHANGED";
        }
    }
}
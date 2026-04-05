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
import tch.com.identityservice.dto.request.admin.NotificationRequest;
import tch.com.identityservice.dto.request.admin.TicketResponseRequest;
import tch.com.identityservice.dto.request.admin.TicketSearchRequest;
import tch.com.identityservice.dto.response.admin.TicketDetailResponse;
import tch.com.identityservice.dto.response.admin.TicketListResponse;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.TicketResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.NotificationRepository;
import tch.com.identityservice.repository.SupportTicketRepository;
import tch.com.identityservice.repository.TicketResponseRepository;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.service.interfaces.AdminSupportService;
import tch.com.identityservice.service.interfaces.EmailService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class AdminSupportServiceImpl implements AdminSupportService {

    SupportTicketRepository supportTicketRepository;
    TicketResponseRepository ticketResponseRepository;
    NotificationRepository notificationRepository;
    UserRepository userRepository;
    EmailService emailService;

    @Override
    public TicketListResponse getTickets(TicketSearchRequest request) {
        try {
            // Tạo đối tượng Pageable cho phân trang và sắp xếp
            Sort sort = Sort.by(
                    request.getSortDirection().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                    request.getSortBy());

            Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

            // Thực hiện tìm kiếm với các điều kiện
            Page<SupportTicket> ticketPage = supportTicketRepository.searchTickets(
                    request.getKeyword(),
                    request.getType(),
                    request.getStatus(),
                    request.getStartDate(),
                    request.getEndDate(),
                    pageable);

            // Chuyển đổi kết quả sang DTO
            List<TicketListResponse.TicketItem> ticketItems = ticketPage.getContent().stream()
                    .map(this::mapToTicketItem)
                    .collect(Collectors.toList());

            // Tạo response
            return TicketListResponse.builder()
                    .tickets(ticketItems)
                    .page(ticketPage.getNumber())
                    .size(ticketPage.getSize())
                    .totalElements(ticketPage.getTotalElements())
                    .totalPages(ticketPage.getTotalPages())
                    .build();
        } catch (Exception e) {
            log.error("Error in getTickets: ", e);
            throw e;
        }
    }

    @Override
    public TicketDetailResponse getTicketDetail(Integer ticketId) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        List<TicketResponse> responses = ticketResponseRepository.findByTicketOrderByCreatedAtAsc(ticket);

        return mapToTicketDetailResponse(ticket, responses);
    }

    @Override
    @Transactional
    public void respondToTicket(TicketResponseRequest request, User admin) {
        SupportTicket ticket = supportTicketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        // Tạo phản hồi mới
        TicketResponse response = TicketResponse.builder()
                .ticket(ticket)
                .user(admin)
                .content(request.getContent())
                .isAdminResponse(true)
                .build();

        ticketResponseRepository.save(response);

        // Cập nhật trạng thái ticket nếu có
        if (request.getNewStatus() != null) {
            ticket.setStatus(request.getNewStatus());

            if (request.getNewStatus() == SupportTicket.TicketStatus.RESOLVED ||
                    request.getNewStatus() == SupportTicket.TicketStatus.CLOSED) {
                ticket.setResolvedAt(LocalDateTime.now());
            }

            supportTicketRepository.save(ticket);
        }

        // Gửi thông báo cho người dùng
        Notification notification = Notification.builder()
                .user(ticket.getUser())
                .title("Phản hồi mới cho yêu cầu hỗ trợ #" + ticket.getId())
                .content("Admin đã phản hồi yêu cầu hỗ trợ của bạn: " + ticket.getSubject())
                .type(Notification.NotificationType.system)
                .build();

        notificationRepository.save(notification);

        // Gửi email thông báo
        try {
            emailService.sendSimpleMessage(
                    ticket.getUser().getEmail(),
                    "Phản hồi mới cho yêu cầu hỗ trợ #" + ticket.getId(),
                    "Xin chào " + ticket.getUser().getFullName() + ",\n\n" +
                            "Admin đã phản hồi yêu cầu hỗ trợ của bạn.\n\n" +
                            "Tiêu đề: " + ticket.getSubject() + "\n" +
                            "Phản hồi: " + request.getContent() + "\n\n" +
                            "Vui lòng đăng nhập vào hệ thống để xem chi tiết.\n\n" +
                            "Trân trọng,\nĐội ngũ hỗ trợ");
        } catch (Exception e) {
            log.error("Error sending email: ", e);
            // Không throw exception để không ảnh hưởng đến luồng xử lý chính
        }
    }

    @Override
    @Transactional
    public void updateTicketStatus(Integer ticketId, SupportTicket.TicketStatus status, User admin) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        ticket.setStatus(status);

        if (status == SupportTicket.TicketStatus.RESOLVED || status == SupportTicket.TicketStatus.CLOSED) {
            ticket.setResolvedAt(LocalDateTime.now());
        }

        supportTicketRepository.save(ticket);

        // Ghi log hành động
        TicketResponse statusUpdate = TicketResponse.builder()
                .ticket(ticket)
                .user(admin)
                .content("Đã cập nhật trạng thái ticket thành: " + status)
                .isAdminResponse(true)
                .build();

        ticketResponseRepository.save(statusUpdate);

        // Gửi thông báo cho người dùng
        Notification notification = Notification.builder()
                .user(ticket.getUser())
                .title("Cập nhật trạng thái yêu cầu hỗ trợ #" + ticket.getId())
                .content("Yêu cầu hỗ trợ của bạn đã được cập nhật trạng thái thành: " + status)
                .type(Notification.NotificationType.system)
                .build();

        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void assignTicket(Integer ticketId, Integer adminId, User currentAdmin) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        User assignedAdmin = userRepository.findById(adminId)
                .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXISTS));

        // Kiểm tra xem người được gán có phải là admin không
        if (assignedAdmin.getRole() != User.UserRole.admin) {
            throw new AppException(ErrorCode.INVALID_ROLE, "Chỉ có thể gán ticket cho admin");
        }

        ticket.setAssignedAdmin(assignedAdmin);
        ticket.setStatus(SupportTicket.TicketStatus.IN_PROGRESS);

        supportTicketRepository.save(ticket);

        // Ghi log hành động
        TicketResponse assignmentLog = TicketResponse.builder()
                .ticket(ticket)
                .user(currentAdmin)
                .content("Đã gán ticket cho admin: " + assignedAdmin.getUsername())
                .isAdminResponse(true)
                .build();

        ticketResponseRepository.save(assignmentLog);
    }

    @Override
    @Transactional
    public void updateTicketPriority(Integer ticketId, Integer priorityLevel, User admin) {
        if (priorityLevel < 1 || priorityLevel > 3) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Mức độ ưu tiên phải từ 1 đến 3");
        }

        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        ticket.setPriorityLevel(priorityLevel);
        supportTicketRepository.save(ticket);

        // Ghi log hành động
        TicketResponse priorityUpdate = TicketResponse.builder()
                .ticket(ticket)
                .user(admin)
                .content("Đã cập nhật mức độ ưu tiên thành: " +
                        (priorityLevel == 1 ? "Thấp" : priorityLevel == 2 ? "Trung bình" : "Cao"))
                .isAdminResponse(true)
                .build();

        ticketResponseRepository.save(priorityUpdate);
    }

    @Override
    @Transactional
    public void sendNotification(NotificationRequest request, User admin) {
        List<User> recipients = new ArrayList<>();

        // Xác định người nhận thông báo
        if (request.isSendToAll()) {
            // Không cần thêm người dùng vào danh sách, sẽ gửi cho tất cả
        } else if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
            // Gửi cho danh sách người dùng cụ thể
            for (Integer userId : request.getUserIds()) {
                userRepository.findById(userId).ifPresent(recipients::add);
            }
        } else if (request.getTargetRole() != null) {
            // Gửi cho nhóm người dùng cụ thể
            recipients = userRepository.findByRole(request.getTargetRole());
        } else {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Vui lòng chỉ định người nhận thông báo");
        }

        // Tạo và lưu thông báo
        if (request.isSendToAll()) {
            // Tạo thông báo chung cho tất cả người dùng
            Notification notification = Notification.builder()
                    .title(request.getTitle())
                    .content(request.getContent())
                    .type(request.getType())
                    .targetGroup("all")
                    .build();

            notificationRepository.save(notification);

            // Ghi log
            log.info("Admin {} đã gửi thông báo cho tất cả người dùng: {}",
                    admin.getUsername(), request.getTitle());
        } else if (request.getTargetRole() != null) {
            // Tạo thông báo cho nhóm người dùng
            Notification notification = Notification.builder()
                    .title(request.getTitle())
                    .content(request.getContent())
                    .type(request.getType())
                    .targetGroup(request.getTargetRole().toString())
                    .build();

            notificationRepository.save(notification);

            // Ghi log
            log.info("Admin {} đã gửi thông báo cho nhóm {}: {}",
                    admin.getUsername(), request.getTargetRole(), request.getTitle());
        } else {
            // Tạo thông báo cho từng người dùng cụ thể
            for (User recipient : recipients) {
                Notification notification = Notification.builder()
                        .user(recipient)
                        .title(request.getTitle())
                        .content(request.getContent())
                        .type(request.getType())
                        .build();

                notificationRepository.save(notification);
            }

            // Ghi log
            log.info("Admin {} đã gửi thông báo cho {} người dùng: {}",
                    admin.getUsername(), recipients.size(), request.getTitle());
        }

        // Gửi email nếu được yêu cầu
        if (request.isSendEmail()) {
            if (request.isSendToAll() || request.getTargetRole() != null) {
                // Gửi email hàng loạt (có thể sử dụng hàng đợi hoặc xử lý bất đồng bộ)
                // Đây chỉ là mã giả, cần triển khai thực tế
                log.info("Đã thêm thông báo vào hàng đợi gửi email hàng loạt");
            } else {
                // Gửi email cho từng người dùng cụ thể
                for (User recipient : recipients) {
                    try {
                        emailService.sendSimpleMessage(
                                recipient.getEmail(),
                                request.getTitle(),
                                "Xin chào " + recipient.getFullName() + ",\n\n" +
                                        request.getContent() + "\n\n" +
                                        "Trân trọng,\nĐội ngũ hỗ trợ");
                    } catch (Exception e) {
                        log.error("Error sending email to {}: {}", recipient.getEmail(), e.getMessage());
                    }
                }
            }
        }
    }

    @Override
    public TicketListResponse getUserSupportHistory(Integer userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXISTS));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<SupportTicket> ticketPage = supportTicketRepository.findByUser(user, pageable);

        List<TicketListResponse.TicketItem> ticketItems = ticketPage.getContent().stream()
                .map(this::mapToTicketItem)
                .collect(Collectors.toList());

        return TicketListResponse.builder()
                .tickets(ticketItems)
                .page(ticketPage.getNumber())
                .size(ticketPage.getSize())
                .totalElements(ticketPage.getTotalElements())
                .totalPages(ticketPage.getTotalPages())
                .build();
    }

    // Helper methods
    private TicketListResponse.TicketItem mapToTicketItem(SupportTicket ticket) {
        return TicketListResponse.TicketItem.builder()
                .id(ticket.getId())
                .subject(ticket.getSubject())
                .userEmail(ticket.getUser().getEmail())
                .userName(ticket.getUser().getFullName())
                .type(ticket.getType())
                .status(ticket.getStatus())
                .priorityLevel(ticket.getPriorityLevel())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .assignedAdminName(ticket.getAssignedAdmin() != null ? ticket.getAssignedAdmin().getFullName() : null)
                .build();
    }

    private TicketDetailResponse mapToTicketDetailResponse(SupportTicket ticket, List<TicketResponse> responses) {
        // Map thông tin người dùng
        TicketDetailResponse.UserInfo userInfo = TicketDetailResponse.UserInfo.builder()
                .id(ticket.getUser().getId())
                .username(ticket.getUser().getUsername())
                .email(ticket.getUser().getEmail())
                .fullName(ticket.getUser().getFullName())
                .phone(ticket.getUser().getPhone())
                .build();

        // Map thông tin admin được gán (nếu có)
        TicketDetailResponse.AdminInfo adminInfo = null;
        if (ticket.getAssignedAdmin() != null) {
            adminInfo = TicketDetailResponse.AdminInfo.builder()
                    .id(ticket.getAssignedAdmin().getId())
                    .username(ticket.getAssignedAdmin().getUsername())
                    .email(ticket.getAssignedAdmin().getEmail())
                    .fullName(ticket.getAssignedAdmin().getFullName())
                    .build();
        }

        // Map danh sách phản hồi
        List<TicketDetailResponse.ResponseItem> responseItems = responses.stream()
                .map(response -> TicketDetailResponse.ResponseItem.builder()
                        .id(response.getId())
                        .content(response.getContent())
                        .isAdminResponse(response.isAdminResponse())
                        .responderName(response.getUser().getFullName())
                        .createdAt(response.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // Tạo và trả về response
        return TicketDetailResponse.builder()
                .id(ticket.getId())
                .subject(ticket.getSubject())
                .content(ticket.getContent())
                .type(ticket.getType())
                .status(ticket.getStatus())
                .priorityLevel(ticket.getPriorityLevel())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .user(userInfo)
                .assignedAdmin(adminInfo)
                .responses(responseItems)
                .build();
    }
}
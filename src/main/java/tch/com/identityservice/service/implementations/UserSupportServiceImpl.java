package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.user.CreateTicketRequest;
import tch.com.identityservice.dto.request.user.TicketReplyRequest;
import tch.com.identityservice.dto.response.user.NotificationListResponse;
import tch.com.identityservice.dto.response.user.TicketDetailResponse;
import tch.com.identityservice.dto.response.user.TicketListResponse;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.SupportTicketResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.NotificationRepository;
import tch.com.identityservice.repository.SupportTicketRepository;
import tch.com.identityservice.repository.SupportTicketResponseRepository;
import tch.com.identityservice.service.interfaces.UserSupportService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSupportServiceImpl implements UserSupportService {

    private final SupportTicketRepository ticketRepository;
    private final SupportTicketResponseRepository responseRepository;
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void createTicket(CreateTicketRequest request, User user) {
        SupportTicket ticket = SupportTicket.builder()
                .user(user)
                .subject(request.getSubject())
                .content(request.getContent())
                .type(request.getType())
                .status(SupportTicket.TicketStatus.PENDING)
                .priorityLevel(3) // Mức độ ưu tiên mặc định
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        ticketRepository.save(ticket);
        log.info("User {} created a new support ticket: {}", user.getUsername(), ticket.getId());
    }

    @Override
    public TicketListResponse getUserTickets(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<SupportTicket> ticketsPage = ticketRepository.findByUser(user, pageable);

        List<TicketListResponse.TicketItem> ticketItems = ticketsPage.getContent().stream()
                .map(ticket -> {
                    // Kiểm tra xem có phản hồi mới không
                    boolean hasNewResponses = responseRepository.existsByTicketAndResponderRoleAndCreatedAtAfter(
                            ticket,
                            User.UserRole.admin,
                            ticket.getUpdatedAt());

                    return TicketListResponse.TicketItem.builder()
                            .id(ticket.getId())
                            .subject(ticket.getSubject())
                            .type(ticket.getType())
                            .status(ticket.getStatus())
                            .createdAt(ticket.getCreatedAt())
                            .updatedAt(ticket.getUpdatedAt())
                            .hasNewResponses(hasNewResponses)
                            .build();
                })
                .collect(Collectors.toList());

        return TicketListResponse.builder()
                .tickets(ticketItems)
                .page(page)
                .size(size)
                .totalElements(ticketsPage.getTotalElements())
                .totalPages(ticketsPage.getTotalPages())
                .build();
    }

    @Override
    public TicketDetailResponse getTicketDetail(Integer ticketId, User user) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        // Kiểm tra xem ticket có thuộc về user không
        if (!ticket.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền xem ticket này");
        }

        List<SupportTicketResponse> responses = responseRepository.findByTicketOrderByCreatedAtAsc(ticket);

        List<TicketDetailResponse.ResponseItem> responseItems = responses.stream()
                .map(response -> TicketDetailResponse.ResponseItem.builder()
                        .id(response.getId())
                        .content(response.getContent())
                        .isAdminResponse(response.getResponderRole() == User.UserRole.admin)
                        .responderName(response.getResponderName())
                        .createdAt(response.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return TicketDetailResponse.builder()
                .id(ticket.getId())
                .subject(ticket.getSubject())
                .content(ticket.getContent())
                .type(ticket.getType())
                .status(ticket.getStatus())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .responses(responseItems)
                .build();
    }

    @Override
    @Transactional
    public void replyToTicket(TicketReplyRequest request, User user) {
        SupportTicket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Ticket không tồn tại"));

        // Kiểm tra xem ticket có thuộc về user không
        if (!ticket.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền phản hồi ticket này");
        }

        // Kiểm tra xem ticket có đang mở không
        if (ticket.getStatus() == SupportTicket.TicketStatus.RESOLVED ||
                ticket.getStatus() == SupportTicket.TicketStatus.CLOSED) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Ticket đã đóng hoặc đã giải quyết, không thể phản hồi");
        }

        SupportTicketResponse response = SupportTicketResponse.builder()
                .ticket(ticket)
                .content(request.getContent())
                .responderId(user.getId())
                .responderName(user.getFullName())
                .responderRole(user.getRole())
                .createdAt(LocalDateTime.now())
                .build();

        responseRepository.save(response);

        // Cập nhật thời gian cập nhật của ticket
        ticket.setUpdatedAt(LocalDateTime.now());

        // Nếu ticket đang ở trạng thái PENDING, chuyển sang IN_PROGRESS
        if (ticket.getStatus() == SupportTicket.TicketStatus.PENDING) {
            ticket.setStatus(SupportTicket.TicketStatus.IN_PROGRESS);
        }

        ticketRepository.save(ticket);

        log.info("User {} replied to ticket {}", user.getUsername(), ticket.getId());
    }

    @Override
    public NotificationListResponse getUserNotifications(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Notification> notificationsPage = notificationRepository.findByUser(user, pageable);

        List<NotificationListResponse.NotificationItem> notificationItems = notificationsPage.getContent().stream()
                .map(notification -> NotificationListResponse.NotificationItem.builder()
                        .id(notification.getId())
                        .title(notification.getTitle())
                        .content(notification.getContent())
                        .type(notification.getType())
                        .isRead(notification.isRead())
                        .createdAt(notification.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return NotificationListResponse.builder()
                .notifications(notificationItems)
                .page(page)
                .size(size)
                .totalElements(notificationsPage.getTotalElements())
                .totalPages(notificationsPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public void markNotificationAsRead(Integer notificationId, User user) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Thông báo không tồn tại"));

        // Kiểm tra xem thông báo có thuộc về user không
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Bạn không có quyền đánh dấu thông báo này");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    public Long getUnreadNotificationCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }
}
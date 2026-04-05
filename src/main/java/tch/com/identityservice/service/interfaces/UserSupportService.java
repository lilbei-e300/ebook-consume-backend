package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.user.CreateTicketRequest;
import tch.com.identityservice.dto.request.user.TicketReplyRequest;
import tch.com.identityservice.dto.response.user.NotificationListResponse;
import tch.com.identityservice.dto.response.user.TicketDetailResponse;
import tch.com.identityservice.dto.response.user.TicketListResponse;
import tch.com.identityservice.entity.User;

public interface UserSupportService {

    // Tạo ticket hỗ trợ mới
    void createTicket(CreateTicketRequest request, User user);

    // Lấy danh sách ticket của người dùng
    TicketListResponse getUserTickets(User user, int page, int size);

    // Lấy chi tiết ticket
    TicketDetailResponse getTicketDetail(Integer ticketId, User user);

    // Phản hồi ticket
    void replyToTicket(TicketReplyRequest request, User user);

    // Lấy danh sách thông báo của người dùng
    NotificationListResponse getUserNotifications(User user, int page, int size);

    // Đánh dấu thông báo đã đọc
    void markNotificationAsRead(Integer notificationId, User user);

    // Lấy số lượng thông báo chưa đọc
    Long getUnreadNotificationCount(User user);
}
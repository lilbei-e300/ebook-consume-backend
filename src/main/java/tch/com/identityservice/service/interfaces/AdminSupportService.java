package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.admin.NotificationRequest;
import tch.com.identityservice.dto.request.admin.TicketResponseRequest;
import tch.com.identityservice.dto.request.admin.TicketSearchRequest;
import tch.com.identityservice.dto.response.admin.TicketDetailResponse;
import tch.com.identityservice.dto.response.admin.TicketListResponse;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.User;

public interface AdminSupportService {

    // Lấy danh sách ticket hỗ trợ với phân trang và tìm kiếm
    TicketListResponse getTickets(TicketSearchRequest request);

    // Lấy chi tiết ticket hỗ trợ
    TicketDetailResponse getTicketDetail(Integer ticketId);

    // Phản hồi ticket hỗ trợ
    void respondToTicket(TicketResponseRequest request, User admin);

    // Cập nhật trạng thái ticket
    void updateTicketStatus(Integer ticketId, SupportTicket.TicketStatus status, User admin);

    // Gán ticket cho admin
    void assignTicket(Integer ticketId, Integer adminId, User currentAdmin);

    // Cập nhật mức độ ưu tiên của ticket
    void updateTicketPriority(Integer ticketId, Integer priorityLevel, User admin);

    // Gửi thông báo cho người dùng
    void sendNotification(NotificationRequest request, User admin);

    // Lấy lịch sử hỗ trợ của một người dùng
    TicketListResponse getUserSupportHistory(Integer userId, int page, int size);
}
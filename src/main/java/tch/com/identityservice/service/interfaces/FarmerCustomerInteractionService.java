package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.farmer.MessageRequest;
import tch.com.identityservice.dto.request.farmer.ReplyCommentRequest;
import tch.com.identityservice.dto.response.farmer.CustomerInteractionResponse;
import tch.com.identityservice.dto.response.farmer.CustomerListResponse;
import tch.com.identityservice.dto.response.farmer.MessageListResponse;
import tch.com.identityservice.dto.response.farmer.ReviewListResponse;
import tch.com.identityservice.entity.User;

public interface FarmerCustomerInteractionService {

    /**
     * Lấy danh sách tương tác chưa đọc/chưa trả lời
     * 
     * @param farmer Nông dân đăng nhập
     * @param type   Loại tương tác (messages, reviews, all)
     * @return Danh sách tương tác chưa đọc/chưa trả lời
     */
    CustomerInteractionResponse getUnreadInteractions(User farmer, String type);

    /**
     * Lấy danh sách tin nhắn theo khách hàng
     * 
     * @param farmer     Nông dân đăng nhập
     * @param customerId ID của khách hàng
     * @param page       Số trang
     * @param size       Kích thước trang
     * @return Danh sách tin nhắn trao đổi với khách hàng
     */
    MessageListResponse getMessagesByCustomer(User farmer, Integer customerId, Integer page, Integer size);

    /**
     * Lấy danh sách bình luận sản phẩm
     * 
     * @param farmer    Nông dân đăng nhập
     * @param productId ID sản phẩm (có thể null để lấy tất cả sản phẩm)
     * @param replied   Lọc đã phản hồi hay chưa phản hồi (có thể null để lấy tất
     *                  cả)
     * @param page      Số trang
     * @param size      Kích thước trang
     * @return Danh sách bình luận sản phẩm
     */
    ReviewListResponse getProductReviews(User farmer, Integer productId, Boolean replied, Integer page, Integer size);

    /**
     * Lấy danh sách khách hàng đã tương tác
     * 
     * @param farmer  Nông dân đăng nhập
     * @param keyword Từ khóa tìm kiếm khách hàng
     * @param page    Số trang
     * @param size    Kích thước trang
     * @return Danh sách khách hàng
     */
    CustomerListResponse getCustomers(User farmer, String keyword, Integer page, Integer size);

    /**
     * Gửi tin nhắn cho khách hàng
     * 
     * @param farmer  Nông dân đăng nhập
     * @param request Thông tin tin nhắn cần gửi
     */
    void sendMessage(User farmer, MessageRequest request);

    /**
     * Phản hồi bình luận sản phẩm
     * 
     * @param farmer  Nông dân đăng nhập
     * @param request Thông tin phản hồi
     */
    void replyReview(User farmer, ReplyCommentRequest request);

    /**
     * Đánh dấu tin nhắn đã đọc
     * 
     * @param farmer    Nông dân đăng nhập
     * @param messageId ID tin nhắn
     * @return Kết quả đánh dấu (true nếu thành công)
     */
    Boolean markMessageAsRead(User farmer, Integer messageId);

    /**
     * Đánh dấu tất cả tin nhắn từ khách hàng đã đọc
     * 
     * @param farmer     Nông dân đăng nhập
     * @param customerId ID khách hàng
     * @return Kết quả đánh dấu (true nếu thành công)
     */
    Boolean markAllMessagesAsRead(User farmer, Integer customerId);
}
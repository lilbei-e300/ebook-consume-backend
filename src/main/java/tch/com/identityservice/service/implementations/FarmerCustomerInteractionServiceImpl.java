package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.farmer.MessageRequest;
import tch.com.identityservice.dto.request.farmer.ReplyCommentRequest;
import tch.com.identityservice.dto.response.farmer.CustomerInteractionResponse;
import tch.com.identityservice.dto.response.farmer.CustomerListResponse;
import tch.com.identityservice.dto.response.farmer.MessageListResponse;
import tch.com.identityservice.dto.response.farmer.ReviewListResponse;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.exception.CustomException;
import tch.com.identityservice.repository.*;
import tch.com.identityservice.service.interfaces.FarmerCustomerInteractionService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmerCustomerInteractionServiceImpl implements FarmerCustomerInteractionService {

    private final MessageRepository messageRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewReplyRepository reviewReplyRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final FarmerRepository farmerRepository;

    @Override
    public CustomerInteractionResponse getUnreadInteractions(User farmer, String type) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        Long unreadMessages = Long.valueOf(messageRepository.countByReceiverAndIsReadFalse(farmer));
        Long unrepliedReviews = reviewReplyRepository.countUnrepliedReviews(farmer.getId());

        List<CustomerInteractionResponse.RecentInteraction> recentInteractions = new ArrayList<>();

        // Lấy tin nhắn chưa đọc gần đây
        if (type == null || type.equalsIgnoreCase("message")) {
            Page<Message> unreadMessagePage = messageRepository.findByReceiverAndIsReadFalseOrderBySentAtDesc(
                    farmer, PageRequest.of(0, 5));

            for (Message message : unreadMessagePage) {
                CustomerInteractionResponse.RecentInteraction interaction = CustomerInteractionResponse.RecentInteraction
                        .builder()
                        .type("message")
                        .id(message.getId())
                        .customerId(message.getSender().getId())
                        .customerName(message.getSender().getFullName())
                        .customerAvatar(null) // Không có trường avatar trong User
                        .content(message.getContent())
                        .timestamp(message.getSentAt())
                        .status("unread")
                        .build();

                if (message.getOrder() != null) {
                    interaction.setRelatedEntityId(message.getOrder().getId());
                    interaction.setRelatedEntityName("Đơn hàng #" + message.getOrder().getId());
                }

                recentInteractions.add(interaction);
            }
        }

        // Lấy đánh giá chưa phản hồi gần đây
        if (type == null || type.equalsIgnoreCase("review")) {
            Page<Review> unrepliedReviewPage = reviewReplyRepository.findUnrepliedReviews(
                    farmer.getId(), PageRequest.of(0, 5));

            for (Review review : unrepliedReviewPage) {
                CustomerInteractionResponse.RecentInteraction interaction = CustomerInteractionResponse.RecentInteraction
                        .builder()
                        .type("review")
                        .id(review.getId())
                        .customerId(review.getConsumer().getId())
                        .customerName(review.getConsumer().getFullName())
                        .customerAvatar(null) // Không có trường avatar trong User
                        .content(review.getComment())
                        .timestamp(review.getCreatedAt())
                        .relatedEntityId(review.getProduct().getId())
                        .relatedEntityName(review.getProduct().getName())
                        .status("unreplied")
                        .build();

                recentInteractions.add(interaction);
            }
        }

        // Sắp xếp theo thời gian gần nhất
        recentInteractions
                .sort(Comparator.comparing(CustomerInteractionResponse.RecentInteraction::getTimestamp).reversed());

        return CustomerInteractionResponse.builder()
                .totalUnreadMessages(unreadMessages)
                .totalUnrepliedReviews(unrepliedReviews)
                .recentInteractions(recentInteractions)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MessageListResponse getMessagesByCustomer(User farmer, Integer customerId, Integer page, Integer size) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new CustomException("Không tìm thấy khách hàng", HttpStatus.NOT_FOUND));

        Pageable pageable = PageRequest.of(page, size, Sort.by("sentAt").descending());

        // Tìm tin nhắn giữa nông dân và khách hàng
        Page<Message> messagePage = messageRepository.findMessagesBetweenUsers(farmer.getId(), customer.getId(),
                pageable);

        List<MessageListResponse.MessageResponse> messages = messagePage.getContent().stream()
                .map(message -> MessageListResponse.MessageResponse.builder()
                        .id(message.getId())
                        .senderId(message.getSender().getId())
                        .senderName(message.getSender().getFullName())
                        .senderAvatar(null) // Không có trường avatar trong User
                        .content(message.getContent())
                        .imageUrl(message.getImageUrl())
                        .sentAt(message.getSentAt())
                        .isRead(message.getIsRead())
                        .isFarmerMessage(message.getSender().getId().equals(farmer.getId()))
                        .build())
                .collect(Collectors.toList());

        long totalUnread = messageRepository.countUnreadMessagesFromUser(customer.getId(), farmer.getId());

        return MessageListResponse.builder()
                .messages(messages)
                .totalUnread(totalUnread)
                .totalMessages(messagePage.getTotalElements())
                .currentPage(page)
                .totalPages(messagePage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewListResponse getProductReviews(User farmer, Integer productId, Boolean replied, Integer page,
            Integer size) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new CustomException("Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND));

        // Kiểm tra xem sản phẩm có thuộc về nông dân này không
        if (!product.getFarmer().getId().equals(farmer.getId())) {
            throw new CustomException("Sản phẩm không thuộc về nông dân này", HttpStatus.FORBIDDEN);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Review> reviewPage;

        // Lọc theo trạng thái đã phản hồi hoặc chưa phản hồi
        if (replied != null) {
            if (replied) {
                // Tìm đánh giá đã phản hồi
                reviewPage = reviewRepository.findByProduct(product, pageable);
                reviewPage = new PageImpl<>(
                        reviewPage.getContent().stream()
                                .filter(review -> reviewReplyRepository.existsByReview(review))
                                .collect(Collectors.toList()),
                        pageable,
                        reviewPage.getTotalElements());
            } else {
                // Tìm đánh giá chưa phản hồi
                reviewPage = reviewRepository.findByProduct(product, pageable);
                reviewPage = new PageImpl<>(
                        reviewPage.getContent().stream()
                                .filter(review -> !reviewReplyRepository.existsByReview(review))
                                .collect(Collectors.toList()),
                        pageable,
                        reviewPage.getTotalElements());
            }
        } else {
            // Tìm tất cả đánh giá
            reviewPage = reviewRepository.findByProduct(product, pageable);
        }

        List<ReviewListResponse.ReviewResponse> reviews = new ArrayList<>();

        for (Review review : reviewPage) {
            // Lấy URL hình ảnh đại diện của sản phẩm từ danh sách hình ảnh (nếu có)
            String productImageUrl = null;
            if (!product.getImages().isEmpty()) {
                productImageUrl = product.getImages().get(0).getImageUrl();
            }

            ReviewListResponse.ReviewResponse.ReviewResponseBuilder reviewResponseBuilder = ReviewListResponse.ReviewResponse
                    .builder()
                    .id(review.getId())
                    .customerId(review.getConsumer().getId())
                    .customerName(review.getConsumer().getFullName())
                    .customerAvatar(null) // Không có trường avatar trong User
                    .orderId(review.getOrder() != null ? review.getOrder().getId() : null)
                    .rating(review.getRating())
                    .comment(review.getComment())
                    .reviewDate(review.getCreatedAt())
                    .productId(review.getProduct().getId())
                    .productName(review.getProduct().getName())
                    .productImage(productImageUrl);

            // Kiểm tra xem đánh giá đã có phản hồi chưa
            Optional<ReviewReply> replyOpt = reviewReplyRepository.findByReview(review);
            if (replyOpt.isPresent()) {
                ReviewReply reply = replyOpt.get();
                reviewResponseBuilder.reply(
                        ReviewListResponse.ReviewReplyResponse.builder()
                                .id(reply.getId())
                                .replyContent(reply.getContent())
                                .repliedAt(reply.getRepliedAt())
                                .isHighlighted(reply.getIsHighlighted())
                                .build());
            }

            reviews.add(reviewResponseBuilder.build());
        }

        // Đếm số lượng đánh giá chưa phản hồi
        long totalUnreplied = reviewReplyRepository.countUnrepliedReviews(farmer.getId());

        return ReviewListResponse.builder()
                .reviews(reviews)
                .totalUnreplied(totalUnreplied)
                .totalReviews(reviewPage.getTotalElements())
                .currentPage(page)
                .totalPages(reviewPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerListResponse getCustomers(User farmer, String keyword, Integer page, Integer size) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        // Lấy đối tượng Farmer từ User
        Farmer farmerEntity = farmerRepository.findByUserId(farmer.getId())
                .orElseThrow(() -> new CustomException("Không tìm thấy nông dân", HttpStatus.NOT_FOUND));

        Pageable pageable = PageRequest.of(page, size);

        // Tìm danh sách khách hàng đã tương tác với nông dân (đặt hàng, nhắn tin, đánh
        // giá)
        Page<User> customerPage = userRepository.findCustomersInteractedWithFarmer(
                farmer.getId(), keyword, pageable);

        List<CustomerListResponse.CustomerSummary> customers = new ArrayList<>();

        for (User customer : customerPage) {
            // Tính tổng số đơn hàng
            long totalOrders = orderRepository.countByConsumerAndProductFarmer(customer, farmerEntity);

            // Tính tổng chi tiêu
            Double totalSpent = orderRepository.sumTotalAmountByConsumerAndProductFarmer(customer.getId(),
                    farmer.getId());

            // Ngày đặt hàng gần nhất
            LocalDateTime lastOrderDate = orderRepository.findLastOrderDateByConsumerAndProductFarmer(
                    customer.getId(), farmer.getId());

            // Số tin nhắn chưa đọc
            long unreadMessages = messageRepository.countUnreadMessagesFromUser(customer.getId(), farmer.getId());

            // Tìm tương tác gần nhất
            LocalDateTime lastMessageTime = messageRepository.findLastMessageBetweenUsers(
                    farmer.getId(), customer.getId())
                    .map(Message::getSentAt)
                    .orElse(null);

            LocalDateTime lastReviewTime = reviewRepository.findLastReviewByConsumerAndProductFarmer(
                    customer.getId(), farmer.getId())
                    .map(Review::getCreatedAt)
                    .orElse(null);

            LocalDateTime lastInteraction = lastMessageTime;
            if (lastReviewTime != null && (lastInteraction == null || lastReviewTime.isAfter(lastInteraction))) {
                lastInteraction = lastReviewTime;
            }
            if (lastOrderDate != null && (lastInteraction == null || lastOrderDate.isAfter(lastInteraction))) {
                lastInteraction = lastOrderDate;
            }

            // Kiểm tra xem có đang có giao tiếp đang diễn ra không
            boolean hasActiveCommunication = unreadMessages > 0 ||
                    (lastMessageTime != null && lastMessageTime.isAfter(LocalDateTime.now().minusDays(7)));

            customers.add(CustomerListResponse.CustomerSummary.builder()
                    .id(customer.getId())
                    .fullName(customer.getFullName())
                    .email(customer.getEmail())
                    .phone(customer.getPhone())
                    .avatar(null) // Không có trường avatar trong User
                    .totalOrders(totalOrders)
                    .totalSpent(totalSpent != null ? totalSpent : 0.0)
                    .lastOrderDate(lastOrderDate)
                    .unreadMessages(unreadMessages)
                    .lastInteraction(lastInteraction)
                    .hasActiveCommunication(hasActiveCommunication)
                    .build());
        }

        // Sắp xếp theo thời gian tương tác gần nhất và sau đó theo số tin nhắn chưa đọc
        customers.sort((c1, c2) -> {
            if (c1.isHasActiveCommunication() && !c2.isHasActiveCommunication()) {
                return -1;
            } else if (!c1.isHasActiveCommunication() && c2.isHasActiveCommunication()) {
                return 1;
            } else if (c1.getUnreadMessages() > 0 && c2.getUnreadMessages() == 0) {
                return -1;
            } else if (c1.getUnreadMessages() == 0 && c2.getUnreadMessages() > 0) {
                return 1;
            } else if (c1.getLastInteraction() != null && c2.getLastInteraction() != null) {
                return c2.getLastInteraction().compareTo(c1.getLastInteraction());
            } else if (c1.getLastInteraction() != null) {
                return -1;
            } else if (c2.getLastInteraction() != null) {
                return 1;
            } else {
                return 0;
            }
        });

        return CustomerListResponse.builder()
                .customers(customers)
                .totalCustomers(customerPage.getTotalElements())
                .currentPage(page)
                .totalPages(customerPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public void sendMessage(User farmer, MessageRequest request) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new CustomException("Không tìm thấy người nhận", HttpStatus.NOT_FOUND));

        Order order = null;
        if (request.getOrderId() != null) {
            order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new CustomException("Không tìm thấy đơn hàng", HttpStatus.NOT_FOUND));

            // Kiểm tra xem đơn hàng có thuộc về nông dân này không
            if (!order.getFarmer().getId().equals(farmer.getId())) {
                throw new CustomException("Đơn hàng không thuộc về nông dân này", HttpStatus.FORBIDDEN);
            }
        }

        Message message = Message.builder()
                .sender(farmer)
                .receiver(receiver)
                .content(request.getContent())
                .order(order)
                .imageUrl(request.getImageUrl())
                .isRead(false)
                .sentAt(LocalDateTime.now())
                .build();

        messageRepository.save(message);
    }

    @Override
    @Transactional
    public void replyReview(User farmer, ReplyCommentRequest request) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        Review review = reviewRepository.findById(request.getReviewId())
                .orElseThrow(() -> new CustomException("Không tìm thấy đánh giá", HttpStatus.NOT_FOUND));

        // Kiểm tra xem đánh giá có thuộc về sản phẩm của nông dân này không
        if (!review.getProduct().getFarmer().getId().equals(farmer.getId())) {
            throw new CustomException("Đánh giá không thuộc về sản phẩm của nông dân này", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra xem đánh giá đã được trả lời chưa
        if (reviewReplyRepository.existsByReview(review)) {
            throw new CustomException("Đánh giá này đã được trả lời", HttpStatus.BAD_REQUEST);
        }

        // Lấy đối tượng Farmer từ User
        Farmer farmerEntity = farmerRepository.findByUserId(farmer.getId())
                .orElseThrow(() -> new CustomException("Không tìm thấy nông dân", HttpStatus.NOT_FOUND));

        ReviewReply reply = ReviewReply.builder()
                .review(review)
                .farmer(farmerEntity)
                .content(request.getContent())
                .isHighlighted(request.getIsHighlighted())
                .repliedAt(LocalDateTime.now())
                .build();

        reviewReplyRepository.save(reply);
    }

    @Override
    @Transactional
    public Boolean markMessageAsRead(User farmer, Integer messageId) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new CustomException("Không tìm thấy tin nhắn", HttpStatus.NOT_FOUND));

        // Kiểm tra xem tin nhắn có phải gửi đến nông dân này không
        if (!message.getReceiver().getId().equals(farmer.getId())) {
            throw new CustomException("Tin nhắn không gửi đến nông dân này", HttpStatus.FORBIDDEN);
        }

        message.setIsRead(true);
        messageRepository.save(message);

        return true;
    }

    @Override
    @Transactional
    public Boolean markAllMessagesAsRead(User farmer, Integer customerId) {
        if (!(farmer.getRole() == User.UserRole.farmer)) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new CustomException("Không tìm thấy khách hàng", HttpStatus.NOT_FOUND));

        int updatedCount = messageRepository.markAllMessagesAsRead(customer.getId(), farmer.getId());

        return updatedCount > 0;
    }
}
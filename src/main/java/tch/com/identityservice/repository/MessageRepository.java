package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Message;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {
        List<Message> findBySender(User sender);

        List<Message> findByReceiver(User receiver);

        List<Message> findByOrder(Order order);

        @Query("SELECT m FROM Message m WHERE (m.sender = ?1 AND m.receiver = ?2) OR (m.sender = ?2 AND m.receiver = ?1) ORDER BY m.sentAt")
        List<Message> findConversation(User user1, User user2);

        @Query("SELECT m FROM Message m WHERE m.receiver = ?1 AND m.isRead = false")
        List<Message> findUnreadMessages(User receiver);

        @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver = ?1 AND m.isRead = false")
        Long countUnreadMessages(User receiver);

        /**
         * Tìm tất cả tin nhắn giữa hai người dùng, sắp xếp theo thời gian
         */
        @Query("SELECT m FROM Message m WHERE (m.sender.id = :userId1 AND m.receiver.id = :userId2) " +
                        "OR (m.sender.id = :userId2 AND m.receiver.id = :userId1) " +
                        "ORDER BY m.sentAt DESC")
        Page<Message> findMessagesBetweenUsers(@Param("userId1") Integer userId1,
                        @Param("userId2") Integer userId2,
                        Pageable pageable);

        /**
         * Đếm số tin nhắn chưa đọc gửi cho một người dùng từ một người dùng khác
         */
        @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver.id = :receiverId " +
                        "AND m.sender.id = :senderId AND m.isRead = false")
        Integer countUnreadMessagesFromUser(@Param("receiverId") Integer receiverId,
                        @Param("senderId") Integer senderId);

        /**
         * Lấy danh sách tin nhắn chưa đọc của một người dùng
         */
        Page<Message> findByReceiverAndIsReadFalseOrderBySentAtDesc(User receiver, Pageable pageable);

        /**
         * Đánh dấu tất cả tin nhắn từ một người dùng đến người dùng khác là đã đọc
         */
        @Modifying
        @Query("UPDATE Message m SET m.isRead = true WHERE m.receiver.id = :receiverId " +
                        "AND m.sender.id = :senderId AND m.isRead = false")
        int markAllMessagesAsRead(@Param("receiverId") Integer receiverId,
                        @Param("senderId") Integer senderId);

        /**
         * Đếm tổng số tin nhắn chưa đọc của một người dùng
         */
        Integer countByReceiverAndIsReadFalse(User receiver);

        /**
         * Tìm danh sách tin nhắn mới nhất với mỗi farmer
         */
        @Query(value = "SELECT m.* FROM messages m " +
                        "INNER JOIN (" +
                        "   SELECT " +
                        "       CASE " +
                        "           WHEN sender_id = :userId THEN receiver_id " +
                        "           ELSE sender_id " +
                        "       END as other_user_id, " +
                        "       MAX(sent_at) as max_sent_at " +
                        "   FROM messages " +
                        "   WHERE sender_id = :userId OR receiver_id = :userId " +
                        "   GROUP BY " +
                        "       CASE " +
                        "           WHEN sender_id = :userId THEN receiver_id " +
                        "           ELSE sender_id " +
                        "       END" +
                        ") latest ON " +
                        "   (m.sender_id = :userId AND m.receiver_id = latest.other_user_id OR " +
                        "    m.receiver_id = :userId AND m.sender_id = latest.other_user_id) AND " +
                        "   m.sent_at = latest.max_sent_at " +
                        "ORDER BY m.sent_at DESC " +
                        "LIMIT :limit OFFSET :offset", nativeQuery = true)
        List<Message> findUserConversations(@Param("userId") Integer userId,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query(value = "SELECT COUNT(*) FROM (" +
                        "   SELECT " +
                        "       CASE " +
                        "           WHEN sender_id = :userId THEN receiver_id " +
                        "           ELSE sender_id " +
                        "       END as other_user_id " +
                        "   FROM messages " +
                        "   WHERE sender_id = :userId OR receiver_id = :userId " +
                        "   GROUP BY " +
                        "       CASE " +
                        "           WHEN sender_id = :userId THEN receiver_id " +
                        "           ELSE sender_id " +
                        "       END" +
                        ") as unique_conversations", nativeQuery = true)
        Long countUserConversations(@Param("userId") Integer userId);

        /**
         * Tìm tin nhắn cuối cùng giữa hai người dùng
         */
        @Query("SELECT m FROM Message m WHERE (m.sender.id = :userId1 AND m.receiver.id = :userId2) " +
                        "OR (m.sender.id = :userId2 AND m.receiver.id = :userId1) " +
                        "ORDER BY m.sentAt DESC")
        Optional<Message> findLastMessageBetweenUsers(@Param("userId1") Integer userId1,
                        @Param("userId2") Integer userId2);
}
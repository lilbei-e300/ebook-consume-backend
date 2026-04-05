package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.entity.User;

public interface NotificationService {
    /**
     * Gửi thông báo từ người dùng này đến người dùng khác
     * 
     * @param from    Người gửi thông báo
     * @param to      Người nhận thông báo
     * @param title   Tiêu đề thông báo
     * @param message Nội dung thông báo
     */
    void sendNotification(User from, User to, String title, String message);
}
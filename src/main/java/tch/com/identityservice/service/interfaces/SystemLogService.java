package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.entity.SystemLog;

import java.util.List;

public interface SystemLogService {

    /**
     * Ghi log cho hành động của admin
     * 
     * @param actionType  Loại hành động
     * @param description Mô tả hành động
     */
    void logAdminAction(String actionType, String description);

    /**
     * Ghi log hệ thống
     * 
     * @param logLevel Mức độ log
     * @param source   Nguồn phát sinh log
     * @param message  Nội dung log
     */
    void logSystem(String logLevel, String source, String message);

    /**
     * Ghi log thông tin (INFO)
     * 
     * @param source   Nguồn phát sinh log
     * @param message  Nội dung log
     * @param username Tên người dùng (có thể null)
     */
    void logInfo(String source, String message, String username);

    /**
     * Lấy danh sách log hệ thống
     * 
     * @param startTime Thời gian bắt đầu
     * @param endTime   Thời gian kết thúc
     * @param logLevel  Mức độ log
     * @param source    Nguồn phát sinh log
     * @return Danh sách log hệ thống
     */
    List<SystemLog> getLogs(String startTime, String endTime, String logLevel, String source);
}
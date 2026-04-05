package tch.com.identityservice.service;

import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.User;

/**
 * Interface cho dịch vụ quản lý người dùng
 */
public interface UserService {

    /**
     * Lấy thông tin nông dân từ đối tượng người dùng
     * 
     * @param user Đối tượng người dùng
     * @return Đối tượng nông dân tương ứng
     */
    Farmer getFarmerFromUser(User user);
}
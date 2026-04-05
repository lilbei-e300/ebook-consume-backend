package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.service.UserService;

/**
 * Implementation của UserService
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final FarmerRepository farmerRepository;

    @Override
    @Transactional(readOnly = true)
    public Farmer getFarmerFromUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User không thể null");
        }

        if (user.getRole() != User.UserRole.farmer) {
            throw new IllegalArgumentException("User không phải là nông dân");
        }

        return farmerRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy thông tin nông dân cho user id: " + user.getId()));
    }
}
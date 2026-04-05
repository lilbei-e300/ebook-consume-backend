package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.dto.request.farmer.ChangePasswordRequest;
import tch.com.identityservice.dto.request.farmer.UpdateFarmerProfileRequest;
import tch.com.identityservice.dto.response.farmer.FarmerProfileResponse;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.CustomException;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.repository.ReviewRepository;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.service.interfaces.FarmerProfileService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FarmerProfileServiceImpl implements FarmerProfileService {

    private final FarmerRepository farmerRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    // Thư mục lưu trữ ảnh đại diện (có thể thay đổi)
    private static final String UPLOAD_DIR = "uploads/profiles";

    @Override
    @Transactional(readOnly = true)
    public FarmerProfileResponse getProfile(User user) {
        if (user.getRole() != User.UserRole.farmer) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        Farmer farmer = farmerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Không tìm thấy thông tin nông dân", HttpStatus.NOT_FOUND));

        // Lấy các thống kê cần thiết
        Long totalProducts = productRepository.countByFarmerId(farmer.getId());
        Long totalOrders = orderRepository.countByFarmerId(farmer.getId());
        Long totalReviews = reviewRepository.countByFarmerId(farmer.getId());
        Double averageRating = reviewRepository.getAverageRatingByFarmerId(farmer.getId());

        FarmerProfileResponse.ProfileStatistics statistics = FarmerProfileResponse.ProfileStatistics.builder()
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalReviews(totalReviews)
                .averageRating(averageRating != null ? averageRating : 0.0)
                .build();

        return FarmerProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .farmName(farmer.getFarmName())
                .farmAddress(farmer.getFarmAddress())
                .certification(farmer.getCertification())
                .bio(farmer.getBio())
                .imageUrl(null) // Không có trường imageUrl trong User
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .statistics(statistics)
                .build();
    }

    @Override
    @Transactional
    public FarmerProfileResponse updateProfile(User user, UpdateFarmerProfileRequest request) {
        if (user.getRole() != User.UserRole.farmer) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        Farmer farmer = farmerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Không tìm thấy thông tin nông dân", HttpStatus.NOT_FOUND));

        // Kiểm tra email đã tồn tại hay chưa nếu email thay đổi
        if (!user.getEmail().equals(request.getEmail())) {
            userRepository.findByEmail(request.getEmail()).ifPresent(existingUser -> {
                throw new CustomException("Email đã được sử dụng bởi tài khoản khác", HttpStatus.BAD_REQUEST);
            });
        }

        // Kiểm tra tên trang trại đã tồn tại hay chưa nếu tên trang trại thay đổi
        if (!farmer.getFarmName().equals(request.getFarmName())) {
            if (farmerRepository.existsByFarmName(request.getFarmName())) {
                throw new CustomException("Tên trang trại đã tồn tại", HttpStatus.BAD_REQUEST);
            }
        }

        // Cập nhật thông tin User
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setEmail(request.getEmail());
        userRepository.save(user);

        // Cập nhật thông tin Farmer
        farmer.setFarmName(request.getFarmName());
        farmer.setFarmAddress(request.getFarmAddress());
        farmer.setCertification(request.getCertification());
        farmer.setBio(request.getBio());
        farmerRepository.save(farmer);

        // Trả về thông tin đã cập nhật
        return getProfile(user);
    }

    @Override
    @Transactional
    public boolean changePassword(User user, ChangePasswordRequest request) {
        if (user.getRole() != User.UserRole.farmer) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new CustomException("Mật khẩu cũ không đúng", HttpStatus.BAD_REQUEST);
        }

        // Kiểm tra mật khẩu mới và xác nhận mật khẩu
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new CustomException("Mật khẩu mới và xác nhận mật khẩu không khớp", HttpStatus.BAD_REQUEST);
        }

        // Mã hóa và lưu mật khẩu mới
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return true;
    }

    @Override
    @Transactional
    public String updateProfileImage(User user, MultipartFile imageFile) {
        if (user.getRole() != User.UserRole.farmer) {
            throw new CustomException("Người dùng không phải là nông dân", HttpStatus.FORBIDDEN);
        }

        // Kiểm tra xem file có tồn tại và không trống
        if (imageFile == null || imageFile.isEmpty()) {
            throw new CustomException("File ảnh không được để trống", HttpStatus.BAD_REQUEST);
        }

        // Kiểm tra định dạng file
        String contentType = imageFile.getContentType();
        if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
            throw new CustomException("Chỉ hỗ trợ file ảnh định dạng JPG/PNG", HttpStatus.BAD_REQUEST);
        }

        // Kiểm tra kích thước file (tối đa 5MB)
        if (imageFile.getSize() > 5 * 1024 * 1024) {
            throw new CustomException("Kích thước file không được vượt quá 5MB", HttpStatus.BAD_REQUEST);
        }

        try {
            // Tạo thư mục nếu chưa tồn tại
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Tạo tên file mới để tránh trùng lặp
            String originalFilename = Objects.requireNonNull(imageFile.getOriginalFilename());
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = "farmer_" + user.getId() + "_" + UUID.randomUUID() + fileExtension;

            // Lưu file
            Path targetLocation = uploadPath.resolve(newFilename);
            Files.copy(imageFile.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Cập nhật URL ảnh đại diện trong cơ sở dữ liệu (nếu có trường imageUrl)
            // Ví dụ: user.setImageUrl("/uploads/profiles/" + newFilename);
            // userRepository.save(user);

            return "/uploads/profiles/" + newFilename;
        } catch (IOException ex) {
            throw new CustomException("Không thể lưu file ảnh: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
package com.re.smartacademic.service;

import com.re.smartacademic.dto.request.ProfileUpdateRequest;
import com.re.smartacademic.dto.response.UserResponse;
import com.re.smartacademic.entity.User;
import com.re.smartacademic.entity.Userprofile;
import com.re.smartacademic.exception.ResourceNotFoundException;
import com.re.smartacademic.repository.UserRepository;
import com.re.smartacademic.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    /**
     * Lấy thông tin profile của user theo userId.
     */
    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));

        Userprofile profile = profileRepository.findByUserId(userId)
                .orElse(null);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .fullName(profile != null ? profile.getFullName() : "")
                .phone(profile != null ? profile.getPhone() : "")
                .avatarUrl(profile != null ? profile.getAvatarUrl() : null)
                .build();
    }

    /**
     * Cập nhật thông tin profile (fullName, phone, address, dateOfBirth, bio).
     */
    @Transactional
    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        Userprofile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ."));

        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setBio(request.getBio());
        profileRepository.save(profile);
    }

    /**
     * Upload ảnh đại diện – lưu file vào thư mục upload, cập nhật URL trong profile.
     */
    @Transactional
    public void updateAvatar(Long userId, MultipartFile file) throws IOException {
        Userprofile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ."));

        // Tạo tên file duy nhất
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".jpg";
        String newFilename = "avatar_" + userId + "_" + UUID.randomUUID() + extension;

        // Tạo thư mục nếu chưa có
        Path avatarDir = Paths.get(uploadDir, "avatars");
        Files.createDirectories(avatarDir);

        // Lưu file
        Path targetPath = avatarDir.resolve(newFilename);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // Cập nhật URL
        profile.setAvatarUrl("/uploads/avatars/" + newFilename);
        profileRepository.save(profile);
    }
}

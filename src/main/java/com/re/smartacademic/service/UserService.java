package com.re.smartacademic.service;

import com.re.smartacademic.dto.request.RegisterRequest;
import com.re.smartacademic.entity.User;
import com.re.smartacademic.entity.Userprofile;
import com.re.smartacademic.repository.UserRepository;
import com.re.smartacademic.repository.UserProfileRepository;
import com.re.smartacademic.util.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Đăng ký tài khoản mới (mặc định role = STUDENT).
     * Tạo đồng thời User + UserProfile trong 1 transaction.
     */
    @Transactional
    public void register(RegisterRequest request) {

        // Kiểm tra trùng username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }

        // Kiểm tra trùng email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        // Tạo User
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.STUDENT)
                .active(true)
                .build();
        userRepository.save(user);

        // Tạo UserProfile đi kèm
        Userprofile profile = Userprofile.builder()
                .user(user)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .build();
        profileRepository.save(profile);
    }
}

package com.re.smartacademic.dto.response;

import com.re.smartacademic.util.UserRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private boolean active;
    private String fullName;
    private String phone;
    private String avatarUrl;
    // Không có field token – MVC dùng HttpSession, không trả token về client
}
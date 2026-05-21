package com.re.smartacademic.security;
import com.re.smartacademic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security gọi service này mỗi khi cần xác thực user.
 * Load từ DB theo username, wrap vào SecurityUser.
 */
@Service
@RequiredArgsConstructor
@Slf4j  // ← thêm dòng này
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        log.info("[LOGIN ATTEMPT] username = '{}'", username);  // ← thêm

        return userRepository.findByUsername(username)
                .map(user -> {
                    log.info("[LOGIN] Tìm thấy user: {}, role: {}",
                            user.getUsername(), user.getRole());  // ← thêm
                    return new SecurityUser(user);
                })
                .orElseThrow(() -> {
                    log.warn("[LOGIN FAILED] Không tìm thấy username: '{}'", username);  // ← thêm
                    return new UsernameNotFoundException("Không tìm thấy tài khoản: " + username);
                });
    }
}
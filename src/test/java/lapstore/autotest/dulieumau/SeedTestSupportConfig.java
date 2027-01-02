package lapstore.autotest.dulieumau;

import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cung cấp PasswordEncoder và UserDetailsService cho kiểm thử nhánh feature/du-lieu-mau
 * khi nhánh này chưa tích hợp SecurityConfig/AuthUserDetailsService từ feature/dang-nhap-phan-quyen.
 */
@Configuration
public class SeedTestSupportConfig {

    @Bean
    @ConditionalOnMissingBean(PasswordEncoder.class)
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @ConditionalOnMissingBean(UserDetailsService.class)
    public UserDetailsService testUserDetailsService(UserAccountRepository userRepo) {
        return username -> {
            String normalized = username == null ? "" : username.trim();
            UserAccount acc = userRepo.findByUsernameIgnoreCase(normalized)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản."));
            if (!acc.isActive()) {
                throw new LockedException("Tài khoản đã bị khóa.");
            }
            return User.withUsername(acc.getUsername())
                .password(acc.getPasswordHash())
                .roles(acc.getRole().name())
                .build();
        };
    }
}

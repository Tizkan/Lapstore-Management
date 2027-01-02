package lapstore.autotest.dangnhap;

import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Hỗ trợ dữ liệu tài khoản mẫu và trang khung tối thiểu cho kiểm thử UC001
 * khi nhánh feature/dang-nhap-phan-quyen chưa tích hợp DataInitializer và các controller nghiệp vụ khác.
 */
@Configuration
public class AuthTestSupportConfig {

    @Bean
    CommandLineRunner authTestAccountSeeder(UserAccountRepository userRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepo.count() > 0) {
                return;
            }
            String hash = passwordEncoder.encode("123456");
            userRepo.save(new UserAccount("Nguyễn Hoàng Nam", "admin.nam", hash, Role.ADMIN));
            userRepo.save(new UserAccount("Trần Thị Minh Anh", "nv.minhanh", hash, Role.SALES_STAFF));
            UserAccount locked = new UserAccount("Đỗ Minh Tuấn", "tuan.dm", hash, Role.SALES_STAFF);
            locked.lock();
            userRepo.save(locked);
        };
    }

    @Controller
    static class AuthTestStubController {

        @GetMapping({
            "/products/search",
            "/sales/history",
            "/admin/accounts",
            "/admin/products",
            "/admin/manufacturers",
            "/admin/reports"
        })
        public String renderShell() {
            return "test-auth-shell";
        }
    }
}

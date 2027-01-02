package lapstore.autotest.lichsuhoadon;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.repository.CustomerRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.repository.WarrantyRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Hỗ trợ cấu hình bảo mật và dữ liệu mẫu cho kiểm thử nhánh feature/lich-su-hoa-don
 * khi nhánh này chưa tích hợp SecurityConfig và DataInitializer.
 */
@Configuration
public class LichSuHoaDonTestSupportConfig {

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

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/error").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/products/search", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }

    @Bean
    CommandLineRunner lichSuHoaDonTestSeeder(UserAccountRepository userRepo,
                                             ManufacturerRepository manufacturerRepo,
                                             ProductRepository productRepo,
                                             CustomerRepository customerRepo,
                                             InvoiceRepository invoiceRepo,
                                             WarrantyRecordRepository warrantyRepo,
                                             PasswordEncoder passwordEncoder) {
        return args -> {
            if (invoiceRepo.count() > 0) {
                return;
            }
            String hash = passwordEncoder.encode("123456");
            UserAccount adminNam = userRepo.save(new UserAccount("Nguyễn Hoàng Nam", "admin.nam", hash, Role.ADMIN));
            UserAccount minhAnh = userRepo.save(new UserAccount("Trần Thị Minh Anh", "nv.minhanh", hash, Role.SALES_STAFF));
            UserAccount locked = new UserAccount("Đỗ Minh Tuấn", "tuan.dm", hash, Role.SALES_STAFF);
            locked.lock();
            userRepo.save(locked);

            Manufacturer kingston = manufacturerRepo.save(new Manufacturer("Kingston", "RAM & SSD"));
            Manufacturer samsung = manufacturerRepo.save(new Manufacturer("Samsung", "SSD"));
            Manufacturer logitech = manufacturerRepo.save(new Manufacturer("Logitech", "Chuột"));
            Manufacturer keychron = manufacturerRepo.save(new Manufacturer("Keychron", "Bàn phím cơ"));

            Map<String, Product> products = new LinkedHashMap<>();
            products.put("SP-001", productRepo.save(new Product(
                "SP-001", "RAM Kingston Fury Beast 16GB DDR4 3200", ProductCategory.RAM,
                new BigDecimal("950000"), 36, kingston)));
            products.put("SP-005", productRepo.save(new Product(
                "SP-005", "Ổ cứng SSD Samsung 980 512GB NVMe", ProductCategory.STORAGE,
                new BigDecimal("1350000"), 60, samsung)));
            products.put("SP-007", productRepo.save(new Product(
                "SP-007", "Chuột Logitech G304 Lightspeed Wireless", ProductCategory.MOUSE,
                new BigDecimal("790000"), 24, logitech)));
            products.put("SP-008", productRepo.save(new Product(
                "SP-008", "Bàn phím cơ Keychron K2 Pro Wireless", ProductCategory.KEYBOARD,
                new BigDecimal("2150000"), 12, keychron)));

            Customer c1 = customerRepo.save(new Customer("Nguyễn Văn Minh", "0912345678"));
            Customer c2 = customerRepo.save(new Customer("Trần Quốc Bảo", "0987654321"));
            Customer c3 = customerRepo.save(new Customer("Phạm Thị Lan", "0905112233"));

            seedInvoice(invoiceRepo, warrantyRepo, "HD0001", LocalDateTime.now().minusDays(5), c1, minhAnh, products.get("SP-001"), 2);
            seedInvoice(invoiceRepo, warrantyRepo, "HD0002", LocalDateTime.now().minusDays(3), c2, minhAnh, products.get("SP-005"), 1);
            seedInvoice(invoiceRepo, warrantyRepo, "HD0003", LocalDateTime.now().minusDays(1), c3, adminNam, products.get("SP-008"), 1);
            seedInvoice(invoiceRepo, warrantyRepo, "HD0004", LocalDateTime.now().minusMonths(30), c1, minhAnh, products.get("SP-008"), 1);
            seedInvoice(invoiceRepo, warrantyRepo, "HD0005", LocalDateTime.now().minusMonths(26), c2, minhAnh, products.get("SP-007"), 1);
        };
    }

    private void seedInvoice(InvoiceRepository invoiceRepo, WarrantyRecordRepository warrantyRepo,
                             String code, LocalDateTime soldAt, Customer customer,
                             UserAccount staff, Product product, int qty) {
        Invoice inv = new Invoice(code, soldAt, customer, staff);
        inv.addItem(product, qty);
        inv = invoiceRepo.save(inv);
        InvoiceItem savedItem = inv.getItems().get(0);
        warrantyRepo.save(new WarrantyRecord(savedItem, soldAt.toLocalDate(), product.getWarrantyMonths()));
    }

    @Controller
    static class HistoryTestAuthStubController {

        @GetMapping("/login")
        public String loginPage() {
            return "login";
        }

        @GetMapping("/products/search")
        @ResponseBody
        public String searchStub() {
            return "<html><body>Lapstore Search Stub</body></html>";
        }
    }
}

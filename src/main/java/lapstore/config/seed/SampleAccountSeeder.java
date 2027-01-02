package lapstore.config.seed;

import java.util.LinkedHashMap;
import java.util.Map;
import lapstore.entity.AccountStatus;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SampleAccountSeeder {

    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public SampleAccountSeeder(UserAccountRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, UserAccount> seed() {
        String hash = passwordEncoder.encode("123456");
        Map<String, UserAccount> users = new LinkedHashMap<>();

        users.put("admin.nam", userRepo.save(new UserAccount("Nguyễn Hoàng Nam", "admin.nam", hash, Role.ADMIN)));

        UserAccount tuanLocked = new UserAccount("Đỗ Minh Tuấn", "tuan.dm", hash, Role.SALES_STAFF);
        tuanLocked.setStatus(AccountStatus.LOCKED);
        users.put("tuan.dm", userRepo.save(tuanLocked));

        users.put("hai.lv", userRepo.save(new UserAccount("Lê Văn Hải", "hai.lv", hash, Role.SALES_STAFF)));
        users.put("ha.vt", userRepo.save(new UserAccount("Vũ Thu Hà", "ha.vt", hash, Role.ADMIN)));
        users.put("nv.minhanh", userRepo.save(new UserAccount("Trần Thị Minh Anh", "nv.minhanh", hash, Role.SALES_STAFF)));
        users.put("huy.hg", userRepo.save(new UserAccount("Hoàng Gia Huy", "huy.hg", hash, Role.SALES_STAFF)));
        return users;
    }
}

package lapstore.unit.config.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Map;
import lapstore.config.seed.SampleAccountSeeder;
import lapstore.entity.AccountStatus;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SampleAccountSeederTest {

    @Mock private UserAccountRepository userRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private SampleAccountSeeder seeder;

    @Test
    void seed_shouldCreateSixAccountsWithLockedTuanAndHashedPasswords() {
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$hash");
        when(userRepo.save(any(UserAccount.class))).thenAnswer(i -> i.getArgument(0));

        Map<String, UserAccount> users = seeder.seed();

        assertThat(users).hasSize(6);
        assertThat(users.get("admin.nam").getRole()).isEqualTo(Role.ADMIN);
        assertThat(users.get("admin.nam").getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(users.get("nv.minhanh").getRole()).isEqualTo(Role.SALES_STAFF);
        assertThat(users.get("tuan.dm").getStatus()).isEqualTo(AccountStatus.LOCKED);
        assertThat(users.values()).allMatch(u -> "$2a$10$hash".equals(u.getPasswordHash()));
    }
}

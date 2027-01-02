package lapstore.unit.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import lapstore.config.AuthUserDetailsService;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class AuthUserDetailsServiceTest {

    @Mock private UserAccountRepository userAccountRepository;
    @InjectMocks private AuthUserDetailsService authUserDetailsService;

    @Test
    void loadUserByUsername_shouldReturnAdminAuthorityAndTrimUsername() {
        UserAccount admin = new UserAccount("Nguyễn Hoàng Nam", "admin.nam", "$2a$10$hash", Role.ADMIN);
        when(userAccountRepository.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(admin));

        UserDetails details = authUserDetailsService.loadUserByUsername(" admin.nam ");

        assertThat(details.getUsername()).isEqualTo("admin.nam");
        assertThat(details.getPassword()).isEqualTo("$2a$10$hash");
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_shouldReturnSalesStaffAuthorityForActiveStaff() {
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "$2a$10$hash", Role.SALES_STAFF);
        when(userAccountRepository.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(staff));

        UserDetails details = authUserDetailsService.loadUserByUsername("nv.minhanh");

        assertThat(details.getUsername()).isEqualTo("nv.minhanh");
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_SALES_STAFF");
    }

    @Test
    void loadUserByUsername_shouldThrowLockedExceptionForLockedAccount() {
        UserAccount locked = new UserAccount("Đỗ Minh Tuấn", "tuan.dm", "$2a$10$hash", Role.SALES_STAFF);
        locked.lock();
        when(userAccountRepository.findByUsernameIgnoreCase("tuan.dm")).thenReturn(Optional.of(locked));

        assertThatThrownBy(() -> authUserDetailsService.loadUserByUsername("tuan.dm"))
            .isInstanceOf(LockedException.class)
            .hasMessageContaining("khóa");
    }

    @Test
    void loadUserByUsername_shouldThrowUsernameNotFoundForUnknownOrNullUsername() {
        when(userAccountRepository.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());
        when(userAccountRepository.findByUsernameIgnoreCase("")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authUserDetailsService.loadUserByUsername("ghost"))
            .isInstanceOf(UsernameNotFoundException.class);
        assertThatThrownBy(() -> authUserDetailsService.loadUserByUsername(null))
            .isInstanceOf(UsernameNotFoundException.class);
    }
}

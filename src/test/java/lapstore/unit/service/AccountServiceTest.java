package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import lapstore.entity.AccountStatus;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.UserAccountRepository;
import lapstore.service.AccountService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock private UserAccountRepository userRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private AccountService accountService;

    @Test
    void findAll_shouldReturnAccountsOrderedById() {
        UserAccount a1 = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        UserAccount a2 = new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        when(userRepo.findAllByOrderByIdAsc()).thenReturn(List.of(a1, a2));

        assertThat(accountService.findAll()).containsExactly(a1, a2);
    }

    @Test
    void findById_shouldReturnAccountOrThrowWhenMissing() {
        UserAccount acc = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        when(userRepo.findById(1L)).thenReturn(Optional.of(acc));
        when(userRepo.findById(99L)).thenReturn(Optional.empty());

        assertThat(accountService.findById(1L)).isSameAs(acc);
        assertThatThrownBy(() -> accountService.findById(99L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("Không tìm thấy tài khoản");
    }

    @Test
    void createAccount_shouldTrimFieldsHashPasswordAndSaveActiveAccount() {
        when(userRepo.existsByUsernameIgnoreCase("nhanvien02")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$encoded");
        when(userRepo.save(any(UserAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAccount created = accountService.createAccount(" Trần Thị B ", " nhanvien02 ", "secret123", Role.SALES_STAFF);

        assertThat(created.getFullName()).isEqualTo("Trần Thị B");
        assertThat(created.getUsername()).isEqualTo("nhanvien02");
        assertThat(created.getPasswordHash()).isEqualTo("$2a$10$encoded");
        assertThat(created.getRole()).isEqualTo(Role.SALES_STAFF);
        assertThat(created.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void createAccount_shouldRejectNullOrBlankFullName() {
        assertThatThrownBy(() -> accountService.createAccount(null, "u1", "123456", Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Họ tên");
        assertThatThrownBy(() -> accountService.createAccount("   ", "u1", "123456", Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Họ tên");
    }

    @Test
    void createAccount_shouldRejectNullOrBlankUsername() {
        assertThatThrownBy(() -> accountService.createAccount("Bình", null, "123456", Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Tên đăng nhập");
        assertThatThrownBy(() -> accountService.createAccount("Bình", "  ", "123456", Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Tên đăng nhập");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1", "12", "123", "1234", "12345"})
    void createAccount_shouldRejectPasswordsShorterThanSixChars(String shortPass) {
        assertThatThrownBy(() -> accountService.createAccount("Bình", "u1", shortPass, Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("6 ký tự");
    }

    @Test
    void createAccount_shouldRejectNullPassword() {
        assertThatThrownBy(() -> accountService.createAccount("Bình", "u1", null, Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("6 ký tự");
    }

    @Test
    void createAccount_shouldRejectDuplicateUsername() {
        when(userRepo.existsByUsernameIgnoreCase("admin.nam")).thenReturn(true);

        assertThatThrownBy(() -> accountService.createAccount("Nam", "admin.nam", "123456", Role.ADMIN))
            .isInstanceOf(BusinessException.class).hasMessageContaining("đã tồn tại");
        verify(userRepo, never()).save(any());
    }

    @Test
    void updateAccount_shouldKeepPasswordWhenNewPasswordNullOrBlank() {
        UserAccount existing = new UserAccount("Old Name", "hai.lv", "$2a$10$old", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(existing));
        when(userRepo.save(any(UserAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAccount updated = accountService.updateAccount(3L, " Lê Văn Hải Mới ", Role.ADMIN, "   ");

        assertThat(updated.getFullName()).isEqualTo("Lê Văn Hải Mới");
        assertThat(updated.getRole()).isEqualTo(Role.ADMIN);
        assertThat(updated.getPasswordHash()).isEqualTo("$2a$10$old");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateAccount_shouldRehashPasswordWhenValidNewPasswordProvided() {
        UserAccount existing = new UserAccount("Old Name", "hai.lv", "$2a$10$old", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newpass99")).thenReturn("$2a$10$new");
        when(userRepo.save(any(UserAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAccount updated = accountService.updateAccount(3L, "Lê Văn Hải", Role.SALES_STAFF, "newpass99");

        assertThat(updated.getPasswordHash()).isEqualTo("$2a$10$new");
    }

    @Test
    void updateAccount_shouldRejectBlankFullNameOrShortNewPassword() {
        UserAccount existing = new UserAccount("Old", "hai.lv", "$2a$10$old", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> accountService.updateAccount(3L, "  ", Role.SALES_STAFF, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Họ tên");
        assertThatThrownBy(() -> accountService.updateAccount(3L, "Hải", Role.SALES_STAFF, "12345"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("6 ký tự");
    }

    @Test
    void toggleLock_shouldRejectSelfLockIgnoringCase() {
        UserAccount target = new UserAccount("Lê Văn Hải", "hai.lv", "hash", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(target));

        assertThatThrownBy(() -> accountService.toggleLock(3L, "HAI.LV"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("tự khóa");
        verify(userRepo, never()).save(any());
    }

    @Test
    void toggleLock_shouldLockActiveAccountAndUnlockLockedAccount() {
        UserAccount target = new UserAccount("Lê Văn Hải", "hai.lv", "hash", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(target));
        when(userRepo.save(any(UserAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAccount locked = accountService.toggleLock(3L, "admin.nam");
        assertThat(locked.getStatus()).isEqualTo(AccountStatus.LOCKED);

        UserAccount unlocked = accountService.toggleLock(3L, "admin.nam");
        assertThat(unlocked.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void createAccount_shouldRejectOverlongUsernameOrFullName() {
        assertThatThrownBy(() -> accountService.createAccount("A".repeat(101), "user1", "123456", Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("100 ký tự");
        assertThatThrownBy(() -> accountService.createAccount("User", "u".repeat(51), "123456", Role.SALES_STAFF))
            .isInstanceOf(BusinessException.class).hasMessageContaining("50 ký tự");
    }

    @Test
    void updateAccount_shouldRejectSelfRoleChangeAndOverlongFullName() {
        UserAccount admin = new UserAccount("Nam", "admin.nam", "hash", Role.ADMIN);
        when(userRepo.findById(1L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> accountService.updateAccount(1L, "Nam", Role.SALES_STAFF, null, "ADMIN.NAM"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("tự thay đổi vai trò");
        assertThatThrownBy(() -> accountService.updateAccount(1L, "A".repeat(101), Role.ADMIN, null, "admin.nam"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("100 ký tự");
        verify(userRepo, never()).save(any());
    }
}

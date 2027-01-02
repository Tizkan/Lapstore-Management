package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import lapstore.controller.AccountController;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import lapstore.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock private UserAccountRepository userRepo;
    @Mock private PasswordEncoder passwordEncoder;

    private AccountController controller;

    @BeforeEach
    void setUp() {
        controller = new AccountController(new AccountService(userRepo, passwordEncoder));
    }

    @Test
    void listPage_shouldPopulateAccountsAndOptionalEditAccount() {
        UserAccount admin = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        when(userRepo.findAllByOrderByIdAsc()).thenReturn(List.of(admin));
        when(userRepo.findById(1L)).thenReturn(Optional.of(admin));

        ExtendedModelMap modelNoEdit = new ExtendedModelMap();
        assertThat(controller.listPage(null, modelNoEdit)).isEqualTo("accounts");
        assertThat(modelNoEdit.get("activeMenu")).isEqualTo("accounts");
        assertThat(modelNoEdit.containsAttribute("editAccount")).isFalse();

        ExtendedModelMap modelWithEdit = new ExtendedModelMap();
        assertThat(controller.listPage(1L, modelWithEdit)).isEqualTo("accounts");
        assertThat(modelWithEdit.get("editAccount")).isSameAs(admin);

        when(userRepo.findById(999L)).thenReturn(Optional.empty());
        ExtendedModelMap modelMissing = new ExtendedModelMap();
        assertThat(controller.listPage(999L, modelMissing)).isEqualTo("accounts");
        assertThat(modelMissing.get("errorMessage").toString()).contains("Không tìm thấy");
    }

    @Test
    void create_shouldFlashSuccessOnValidInputAndErrorOnBusinessException() {
        when(userRepo.existsByUsernameIgnoreCase("nv.new")).thenReturn(false);
        when(passwordEncoder.encode("secret99")).thenReturn("$2a$10$hash");
        when(userRepo.save(any(UserAccount.class))).thenAnswer(i -> i.getArgument(0));

        RedirectAttributesModelMap okRa = new RedirectAttributesModelMap();
        assertThat(controller.create("Nhân Viên Mới", "nv.new", "secret99", Role.SALES_STAFF, okRa))
            .isEqualTo("redirect:/admin/accounts");
        assertThat(okRa.getFlashAttributes()).containsKey("successMessage");

        RedirectAttributesModelMap errRa = new RedirectAttributesModelMap();
        assertThat(controller.create("Nhân Viên", "nv.bad", "123", Role.SALES_STAFF, errRa))
            .isEqualTo("redirect:/admin/accounts");
        assertThat(errRa.getFlashAttributes()).containsKey("errorMessage");
    }

    @Test
    void update_shouldFlashSuccessOrErrorAppropriately() {
        UserAccount existing = new UserAccount("Old", "hai.lv", "h", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(existing));
        when(userRepo.save(any(UserAccount.class))).thenAnswer(i -> i.getArgument(0));

        RedirectAttributesModelMap okRa = new RedirectAttributesModelMap();
        assertThat(controller.update(3L, "Hải Mới", Role.ADMIN, "",
            new TestingAuthenticationToken("admin.nam", ""), okRa)).isEqualTo("redirect:/admin/accounts");
        assertThat(okRa.getFlashAttributes()).containsKey("successMessage");

        RedirectAttributesModelMap errRa = new RedirectAttributesModelMap();
        assertThat(controller.update(3L, " ", Role.ADMIN, "",
            new TestingAuthenticationToken("admin.nam", ""), errRa)).isEqualTo("redirect:/admin/accounts");
        assertThat(errRa.getFlashAttributes()).containsKey("errorMessage");

        RedirectAttributesModelMap selfDemoteRa = new RedirectAttributesModelMap();
        assertThat(controller.update(3L, "Hải", Role.SALES_STAFF, "",
            new TestingAuthenticationToken("hai.lv", ""), selfDemoteRa)).isEqualTo("redirect:/admin/accounts");
        assertThat(selfDemoteRa.getFlashAttributes()).containsKey("errorMessage");
    }

    @Test
    void toggleLock_shouldFlashSuccessForTargetAndErrorForSelfLock() {
        UserAccount staff = new UserAccount("Hải", "hai.lv", "h", Role.SALES_STAFF);
        when(userRepo.findById(3L)).thenReturn(Optional.of(staff));
        when(userRepo.save(any(UserAccount.class))).thenAnswer(i -> i.getArgument(0));

        RedirectAttributesModelMap okRa = new RedirectAttributesModelMap();
        assertThat(controller.toggleLock(3L, new TestingAuthenticationToken("admin.nam", ""), okRa))
            .isEqualTo("redirect:/admin/accounts");
        assertThat(okRa.getFlashAttributes().get("successMessage").toString()).contains("Đã khóa");

        RedirectAttributesModelMap errRa = new RedirectAttributesModelMap();
        assertThat(controller.toggleLock(3L, new TestingAuthenticationToken("hai.lv", ""), errRa))
            .isEqualTo("redirect:/admin/accounts");
        assertThat(errRa.getFlashAttributes()).containsKey("errorMessage");
    }
}

package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.AccountStatus;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class UserAccountTest {

    @Test
    void lockAndUnlock_shouldToggleAccountStatusAndActiveFlag() {
        UserAccount staff = new UserAccount("Lê Văn Hải", "hai.lv", "bcryptHash", Role.SALES_STAFF);
        assertThat(staff.isActive()).isTrue();
        assertThat(staff.isAdmin()).isFalse();
        assertThat(staff.getUsername()).isEqualTo("hai.lv");

        staff.lock();
        assertThat(staff.isActive()).isFalse();
        assertThat(staff.getStatus()).isEqualTo(AccountStatus.LOCKED);

        staff.unlock();
        assertThat(staff.isActive()).isTrue();
        assertThat(staff.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void settersAndIsAdmin_shouldUpdateFullNameRolePasswordAndStatus() {
        UserAccount acc = new UserAccount("Nam", "admin.nam", "oldHash", Role.SALES_STAFF);
        assertThat(acc.isAdmin()).isFalse();

        acc.setFullName("Nguyễn Hoàng Nam");
        acc.setRole(Role.ADMIN);
        acc.setPasswordHash("newHash");
        acc.setStatus(AccountStatus.LOCKED);

        assertThat(acc.getFullName()).isEqualTo("Nguyễn Hoàng Nam");
        assertThat(acc.isAdmin()).isTrue();
        assertThat(acc.getPasswordHash()).isEqualTo("newHash");
        assertThat(acc.getStatus()).isEqualTo(AccountStatus.LOCKED);
    }
}

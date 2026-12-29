package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.AccountStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class AccountStatusTest {

    @Test
    void values_shouldContainActiveAndLockedWithVietnameseLabels() {
        assertThat(AccountStatus.values()).containsExactly(AccountStatus.ACTIVE, AccountStatus.LOCKED);
        assertThat(AccountStatus.ACTIVE.getLabel()).isEqualTo("Hoạt động");
        assertThat(AccountStatus.LOCKED.getLabel()).isEqualTo("Đã khóa");
    }
}

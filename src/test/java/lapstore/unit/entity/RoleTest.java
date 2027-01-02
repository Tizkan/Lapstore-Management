package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.Role;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class RoleTest {

    @Test
    void values_shouldContainAdminAndSalesStaffWithLabels() {
        assertThat(Role.values()).containsExactly(Role.ADMIN, Role.SALES_STAFF);
        assertThat(Role.ADMIN.getLabel()).isEqualTo("Admin");
        assertThat(Role.SALES_STAFF.getLabel()).isEqualTo("Nhân viên bán hàng");
    }
}

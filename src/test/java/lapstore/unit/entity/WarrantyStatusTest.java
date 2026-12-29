package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.WarrantyStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class WarrantyStatusTest {

    @Test
    void values_shouldContainValidAndExpiredWithLabels() {
        assertThat(WarrantyStatus.values()).containsExactly(WarrantyStatus.VALID, WarrantyStatus.EXPIRED);
        assertThat(WarrantyStatus.VALID.getLabel()).isEqualTo("Còn bảo hành");
        assertThat(WarrantyStatus.EXPIRED.getLabel()).isEqualTo("Hết bảo hành");
    }
}

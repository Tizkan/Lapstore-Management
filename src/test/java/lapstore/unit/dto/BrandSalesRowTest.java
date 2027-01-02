package lapstore.unit.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import lapstore.dto.BrandSalesRow;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class BrandSalesRowTest {

    @Test
    void record_shouldExposeManufacturerQuantityAndRevenue() {
        BrandSalesRow row = new BrandSalesRow("Samsung", 7, new BigDecimal("9450000"));

        assertThat(row.manufacturerName()).isEqualTo("Samsung");
        assertThat(row.totalQty()).isEqualTo(7);
        assertThat(row.revenue()).isEqualByComparingTo("9450000");
    }
}

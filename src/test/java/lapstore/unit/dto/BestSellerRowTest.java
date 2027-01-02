package lapstore.unit.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import lapstore.dto.BestSellerRow;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class BestSellerRowTest {

    @Test
    void record_shouldExposeAllProductRankingFields() {
        BestSellerRow row = new BestSellerRow("SP-001", "RAM 16GB", "Kingston", 12, new BigDecimal("11400000"));

        assertThat(row.productCode()).isEqualTo("SP-001");
        assertThat(row.productName()).isEqualTo("RAM 16GB");
        assertThat(row.manufacturerName()).isEqualTo("Kingston");
        assertThat(row.totalQty()).isEqualTo(12);
        assertThat(row.revenue()).isEqualByComparingTo("11400000");
    }
}

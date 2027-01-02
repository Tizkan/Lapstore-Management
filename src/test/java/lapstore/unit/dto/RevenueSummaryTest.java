package lapstore.unit.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import lapstore.dto.BestSellerRow;
import lapstore.dto.BrandSalesRow;
import lapstore.dto.RevenueSummary;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class RevenueSummaryTest {

    @Test
    void record_shouldHoldTotalsAndRankedLists() {
        BestSellerRow topProd = new BestSellerRow("SP-001", "RAM 16GB", "Kingston", 5, new BigDecimal("4750000"));
        BrandSalesRow topBrand = new BrandSalesRow("Kingston", 5, new BigDecimal("4750000"));

        RevenueSummary summary = new RevenueSummary(2, 5, new BigDecimal("4750000"), List.of(topProd), List.of(topBrand));

        assertThat(summary.invoiceCount()).isEqualTo(2);
        assertThat(summary.totalUnitsSold()).isEqualTo(5);
        assertThat(summary.totalRevenue()).isEqualByComparingTo("4750000");
        assertThat(summary.topProducts()).containsExactly(topProd);
        assertThat(summary.topBrands()).containsExactly(topBrand);
    }
}

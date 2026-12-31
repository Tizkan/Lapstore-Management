package lapstore.unit.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import lapstore.dto.ProductSearchResult;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
class ProductSearchResultTest {

    @Test
    void of_shouldMapProductInventoryAndSpecificationsAccurately() {
        Manufacturer mfg = new Manufacturer("Logitech", "Mouse");
        Product mouse = new Product("SP-007", "Logitech G304", ProductCategory.MOUSE,
            new BigDecimal("790000"), 24, mfg);
        ReflectionTestUtils.setField(mouse, "id", 7L);
        mouse.addSpecification("DPI", "12000");

        ProductSearchResult result = ProductSearchResult.of(mouse, 2, true);

        assertThat(result.productId()).isEqualTo(7L);
        assertThat(result.code()).isEqualTo("SP-007");
        assertThat(result.name()).isEqualTo("Logitech G304");
        assertThat(result.categoryLabel()).isEqualTo("Chuột");
        assertThat(result.manufacturerName()).isEqualTo("Logitech");
        assertThat(result.sellingPrice()).isEqualByComparingTo("790000");
        assertThat(result.warrantyMonths()).isEqualTo(24);
        assertThat(result.quantityOnHand()).isEqualTo(2);
        assertThat(result.lowStock()).isTrue();
        assertThat(result.specifications()).hasSize(1);
    }
}

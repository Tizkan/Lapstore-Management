package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.ProductCategory;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ProductCategoryTest {

    @Test
    void values_shouldExposeFourHardwareCategoriesWithLabelsAndDefaultSpecs() {
        assertThat(ProductCategory.values()).containsExactly(
            ProductCategory.RAM,
            ProductCategory.STORAGE,
            ProductCategory.MOUSE,
            ProductCategory.KEYBOARD
        );
        assertThat(ProductCategory.RAM.getLabel()).isEqualTo("RAM");
        assertThat(ProductCategory.STORAGE.getLabel()).isEqualTo("Ổ cứng");
        assertThat(ProductCategory.MOUSE.getLabel()).isEqualTo("Chuột");
        assertThat(ProductCategory.KEYBOARD.getLabel()).isEqualTo("Bàn phím");
        assertThat(ProductCategory.RAM.getDefaultSpecKeys()).contains("Chuẩn DDR", "Dung lượng", "Bus");
        assertThat(ProductCategory.MOUSE.getDefaultSpecKeys()).contains("DPI", "Kết nối");
    }
}

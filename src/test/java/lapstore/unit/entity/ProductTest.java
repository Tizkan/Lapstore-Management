package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.ProductSpecification;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ProductTest {

    @Test
    void addSpecification_shouldIgnoreNullOrBlankKeysAndValuesAndTrimValidPairs() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        Product p = new Product("SP-010", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);

        p.addSpecification(" Chuẩn DDR ", " DDR4 ");
        p.addSpecification(null, "16GB");
        p.addSpecification("Bus", null);
        p.addSpecification("   ", "16GB");
        p.addSpecification("Bus", "   ");

        assertThat(p.getSpecifications()).hasSize(1);
        assertThat(p.getSpecifications().get(0).getSpecKey()).isEqualTo("Chuẩn DDR");
        assertThat(p.getSpecifications().get(0).getSpecValue()).isEqualTo("DDR4");
    }

    @Test
    void replaceSpecifications_shouldClearPreviousAndAttachNewOnes() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        Product p = new Product("SP-010", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);
        p.addSpecification("Bus", "2666");

        p.replaceSpecifications(List.of(
            new ProductSpecification(p, "Dung lượng", "32GB"),
            new ProductSpecification(p, "Bus", "3200")
        ));

        assertThat(p.getSpecifications()).hasSize(2);
        assertThat(p.getSpecifications()).extracting(ProductSpecification::getSpecKey)
            .containsExactly("Dung lượng", "Bus");
    }

    @Test
    void deactivateAndSetters_shouldUpdateAllMutableProductFields() {
        Manufacturer m1 = new Manufacturer("Logitech", "Mouse");
        Manufacturer m2 = new Manufacturer("Keychron", "Keyboard");
        Product p = new Product("SP-011", "G304", ProductCategory.MOUSE, new BigDecimal("790000"), 24, m1);

        assertThat(p.isActive()).isTrue();
        p.deactivate();
        assertThat(p.isActive()).isFalse();

        p.setCode("SP-012");
        p.setName("Keychron K2");
        p.setCategory(ProductCategory.KEYBOARD);
        p.setSellingPrice(new BigDecimal("2150000"));
        p.setWarrantyMonths(12);
        p.setManufacturer(m2);
        p.setActive(true);

        assertThat(p.getCode()).isEqualTo("SP-012");
        assertThat(p.getName()).isEqualTo("Keychron K2");
        assertThat(p.getCategory()).isEqualTo(ProductCategory.KEYBOARD);
        assertThat(p.getSellingPrice()).isEqualByComparingTo("2150000");
        assertThat(p.getWarrantyMonths()).isEqualTo(12);
        assertThat(p.getManufacturer()).isSameAs(m2);
        assertThat(p.isActive()).isTrue();
    }
}

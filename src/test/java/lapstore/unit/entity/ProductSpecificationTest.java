package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.ProductSpecification;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ProductSpecificationTest {

    @Test
    void constructor_shouldRetainProductReferenceKeyAndValue() {
        Product product = new Product("SP-001", "RAM 16GB", ProductCategory.RAM,
            new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        ProductSpecification spec = new ProductSpecification(product, "Bus", "3200");

        assertThat(spec.getId()).isNull();
        assertThat(spec.getProduct()).isSameAs(product);
        assertThat(spec.getSpecKey()).isEqualTo("Bus");
        assertThat(spec.getSpecValue()).isEqualTo("3200");
    }
}

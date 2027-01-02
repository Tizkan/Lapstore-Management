package lapstore.unit.config.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Map;
import lapstore.config.seed.SampleProductSeeder;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.repository.ProductRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SampleProductSeederTest {

    @Mock private ProductRepository productRepo;
    @InjectMocks private SampleProductSeeder seeder;

    @Test
    void seed_shouldCreateEightProductsCoveringAllFourCategoriesWithSpecifications() {
        when(productRepo.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        Map<String, Manufacturer> brands = Map.of(
            "Kingston", new Manufacturer("Kingston", ""),
            "Samsung", new Manufacturer("Samsung", ""),
            "Logitech", new Manufacturer("Logitech", ""),
            "Keychron", new Manufacturer("Keychron", ""),
            "Corsair", new Manufacturer("Corsair", "")
        );

        Map<String, Product> products = seeder.seed(brands);

        assertThat(products).hasSize(8);
        assertThat(products.get("SP-001").getCategory()).isEqualTo(ProductCategory.RAM);
        assertThat(products.get("SP-005").getCategory()).isEqualTo(ProductCategory.STORAGE);
        assertThat(products.get("SP-007").getCategory()).isEqualTo(ProductCategory.MOUSE);
        assertThat(products.get("SP-008").getCategory()).isEqualTo(ProductCategory.KEYBOARD);
        assertThat(products.values()).allMatch(p -> !p.getSpecifications().isEmpty());
    }
}

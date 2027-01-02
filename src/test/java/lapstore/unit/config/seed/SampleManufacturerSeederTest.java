package lapstore.unit.config.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Map;
import lapstore.config.seed.SampleManufacturerSeeder;
import lapstore.entity.Manufacturer;
import lapstore.repository.ManufacturerRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class SampleManufacturerSeederTest {

    @Mock private ManufacturerRepository mfgRepo;
    @InjectMocks private SampleManufacturerSeeder seeder;

    @Test
    void seed_shouldCreateFiveHardwareManufacturers() {
        when(mfgRepo.save(any(Manufacturer.class))).thenAnswer(i -> i.getArgument(0));

        Map<String, Manufacturer> brands = seeder.seed();

        assertThat(brands.keySet()).containsExactly("Kingston", "Samsung", "Logitech", "Keychron", "Corsair");
        assertThat(brands.values()).allMatch(m -> !m.getDescription().isBlank());
    }
}

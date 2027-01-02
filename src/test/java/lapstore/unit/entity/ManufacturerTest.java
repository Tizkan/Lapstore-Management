package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.Manufacturer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ManufacturerTest {

    @Test
    void constructorAndSetters_shouldStoreAndUpdateNameAndDescription() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM và SSD");

        assertThat(mfg.getId()).isNull();
        assertThat(mfg.getName()).isEqualTo("Kingston");
        assertThat(mfg.getDescription()).isEqualTo("RAM và SSD");

        mfg.setName("Kingston Technology");
        mfg.setDescription("Thiết bị nhớ");

        assertThat(mfg.getName()).isEqualTo("Kingston Technology");
        assertThat(mfg.getDescription()).isEqualTo("Thiết bị nhớ");
    }
}

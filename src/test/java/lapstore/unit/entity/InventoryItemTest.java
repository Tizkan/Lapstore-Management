package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class InventoryItemTest {

    private Product sampleProduct() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        return new Product("SP-001", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);
    }

    @Test
    void constructor_shouldClampNegativeQuantityAndThresholdToZero() {
        InventoryItem item = new InventoryItem(sampleProduct(), -10, -5);
        assertThat(item.getQuantityOnHand()).isZero();
        assertThat(item.getLowStockThreshold()).isZero();
        assertThat(item.getUpdatedAt()).isNotNull();
        assertThat(item.getProduct().getCode()).isEqualTo("SP-001");
    }

    @Test
    void increase_shouldAddPositiveQuantityAndUpdateTimestamp() {
        InventoryItem item = new InventoryItem(sampleProduct(), 5, 5);
        item.increase(10);
        assertThat(item.getQuantityOnHand()).isEqualTo(15);
        assertThat(item.getUpdatedAt()).isNotNull();
    }

    @Test
    void increase_shouldRejectZeroOrNegativeQuantity() {
        InventoryItem item = new InventoryItem(sampleProduct(), 5, 5);
        assertThatThrownBy(() -> item.increase(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> item.increase(-3)).isInstanceOf(IllegalArgumentException.class);
        assertThat(item.getQuantityOnHand()).isEqualTo(5);
    }

    @Test
    void increase_shouldRejectIntegerOverflow() {
        InventoryItem item = new InventoryItem(sampleProduct(), 1, 5);
        assertThatThrownBy(() -> item.increase(Integer.MAX_VALUE))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("giới hạn tồn kho");
        assertThat(item.getQuantityOnHand()).isEqualTo(1);
    }

    @Test
    void decrease_shouldRejectZeroOrNegativeQuantity() {
        InventoryItem item = new InventoryItem(sampleProduct(), 5, 5);
        assertThatThrownBy(() -> item.decrease(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> item.decrease(-2)).isInstanceOf(IllegalArgumentException.class);
        assertThat(item.getQuantityOnHand()).isEqualTo(5);
    }

    @Test
    void decrease_shouldSubtractExactOrPartialStockAndBlockNegativeStock() {
        InventoryItem item = new InventoryItem(sampleProduct(), 4, 5);
        assertThat(item.hasEnough(0)).isFalse();
        assertThat(item.hasEnough(-1)).isFalse();
        assertThat(item.hasEnough(4)).isTrue();
        assertThat(item.hasEnough(5)).isFalse();

        item.decrease(3);
        assertThat(item.getQuantityOnHand()).isEqualTo(1);

        assertThatThrownBy(() -> item.decrease(2))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("1");
        assertThat(item.getQuantityOnHand()).isEqualTo(1);

        item.decrease(1);
        assertThat(item.getQuantityOnHand()).isZero();
    }

    @Test
    void isLowStock_shouldEvaluateStrictlyBelowThresholdAndRespectThresholdUpdate() {
        InventoryItem item = new InventoryItem(sampleProduct(), 5, 5);
        assertThat(item.isLowStock()).isFalse();

        item.setLowStockThreshold(6);
        assertThat(item.getLowStockThreshold()).isEqualTo(6);
        assertThat(item.isLowStock()).isTrue();

        item.setLowStockThreshold(3);
        assertThat(item.isLowStock()).isFalse();
    }
}

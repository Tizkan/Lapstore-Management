package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lapstore.entity.ImportItem;
import lapstore.entity.ImportReceipt;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ImportItemTest {

    @Test
    void getSubtotal_shouldMultiplyUnitCostByQuantityAccurately() {
        UserAccount admin = new UserAccount("Nam", "admin.nam", "hash", Role.ADMIN);
        Product product = new Product("SP-001", "RAM 16GB", ProductCategory.RAM,
            new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        ImportReceipt receipt = new ImportReceipt("PN0001", LocalDateTime.now(), "Nhập đầu kỳ", admin);

        ImportItem item = new ImportItem(receipt, product, 15, new BigDecimal("712500.50"));

        assertThat(item.getId()).isNull();
        assertThat(item.getReceipt()).isSameAs(receipt);
        assertThat(item.getProduct()).isSameAs(product);
        assertThat(item.getQuantity()).isEqualTo(15);
        assertThat(item.getUnitCost()).isEqualByComparingTo("712500.50");
        assertThat(item.getSubtotal()).isEqualByComparingTo("10687507.50");
    }
}

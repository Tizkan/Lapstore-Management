package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lapstore.entity.ImportReceipt;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ImportReceiptTest {

    @Test
    void addItem_shouldAttachMultipleImportItemsAndExposeReceiptMetadata() {
        UserAccount admin = new UserAccount("Admin", "admin.nam", "h", Role.ADMIN);
        Product ssd = new Product("SP-005", "SSD 512GB", ProductCategory.STORAGE,
            new BigDecimal("1350000"), 60, new Manufacturer("Samsung", ""));
        Product ram = new Product("SP-001", "RAM 16GB", ProductCategory.RAM,
            new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        LocalDateTime importedAt = LocalDateTime.of(2026, 12, 15, 9, 0);

        ImportReceipt receipt = new ImportReceipt("PN0002", importedAt, "Nhập bổ sung", admin);
        assertThat(receipt.getItems()).isEmpty();

        receipt.addItem(ssd, 4, new BigDecimal("1000000"));
        receipt.addItem(ram, 10, new BigDecimal("700000"));

        assertThat(receipt.getReceiptCode()).isEqualTo("PN0002");
        assertThat(receipt.getImportedAt()).isEqualTo(importedAt);
        assertThat(receipt.getNote()).isEqualTo("Nhập bổ sung");
        assertThat(receipt.getCreatedBy()).isSameAs(admin);
        assertThat(receipt.getItems()).hasSize(2);
        assertThat(receipt.getItems().get(0).getSubtotal()).isEqualByComparingTo("4000000");
        assertThat(receipt.getItems().get(1).getSubtotal()).isEqualByComparingTo("7000000");
    }
}

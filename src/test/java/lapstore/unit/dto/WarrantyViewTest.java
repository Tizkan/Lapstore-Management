package lapstore.unit.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lapstore.dto.WarrantyView;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.entity.WarrantyRecord;
import lapstore.entity.WarrantyStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class WarrantyViewTest {

    @Test
    void from_shouldMapFieldsAndComputeDynamicWarrantyStatus() {
        Product kb = new Product("SP-008", "Keychron K2", ProductCategory.KEYBOARD,
            new BigDecimal("2150000"), 12, new Manufacturer("Keychron", ""));
        Invoice inv = new Invoice("HD0099", LocalDateTime.of(2025, 1, 10, 10, 0),
            new Customer("Minh", "0912345678"),
            new UserAccount("Staff", "nv.minhanh", "h", Role.SALES_STAFF));
        InvoiceItem item = inv.addItem(kb, 1);
        WarrantyRecord record = new WarrantyRecord(item, LocalDate.of(2025, 1, 10), 12);

        WarrantyView validView = WarrantyView.from(record, LocalDate.of(2026, 1, 10));
        assertThat(validView.invoiceCode()).isEqualTo("HD0099");
        assertThat(validView.customerPhone()).isEqualTo("0912345678");
        assertThat(validView.productCode()).isEqualTo("SP-008");
        assertThat(validView.status()).isEqualTo(WarrantyStatus.VALID);

        WarrantyView expiredView = WarrantyView.from(record, LocalDate.of(2026, 1, 11));
        assertThat(expiredView.status()).isEqualTo(WarrantyStatus.EXPIRED);
    }
}

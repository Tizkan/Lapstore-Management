package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lapstore.entity.Customer;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class InvoiceItemTest {

    @Test
    void constructor_shouldSnapshotProductPriceEvenIfProductPriceChangesLater() {
        Product mouse = new Product("SP-007", "Mouse", ProductCategory.MOUSE,
            new BigDecimal("790000"), 24, new Manufacturer("Logitech", ""));
        Invoice inv = new Invoice("HD0010", LocalDateTime.now(),
            new Customer("Lan", "0905112233"),
            new UserAccount("Staff", "nv.minhanh", "h", Role.SALES_STAFF));

        InvoiceItem item = inv.addItem(mouse, 3);
        mouse.setSellingPrice(new BigDecimal("990000"));

        assertThat(item.getUnitPrice()).isEqualByComparingTo("790000");
        assertThat(item.getLineTotal()).isEqualByComparingTo("2370000");
    }
}

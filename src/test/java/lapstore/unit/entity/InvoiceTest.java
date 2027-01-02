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
class InvoiceTest {

    @Test
    void newInvoice_shouldStartEmptyWithZeroTotalAmount() {
        Customer customer = new Customer("Minh", "0912345678");
        UserAccount staff = new UserAccount("Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        LocalDateTime soldAt = LocalDateTime.of(2026, 12, 20, 14, 30);

        Invoice invoice = new Invoice("HD0001", soldAt, customer, staff);

        assertThat(invoice.isEmpty()).isTrue();
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo("0");
        assertThat(invoice.getInvoiceCode()).isEqualTo("HD0001");
        assertThat(invoice.getSoldAt()).isEqualTo(soldAt);
        assertThat(invoice.getCustomer()).isSameAs(customer);
        assertThat(invoice.getSoldBy()).isSameAs(staff);
    }

    @Test
    void addItem_shouldSnapshotUnitPriceAndComputeExactBigDecimalTotal() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        Product ram = new Product("SP-001", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);
        Product ssd = new Product("SP-005", "SSD 512GB", ProductCategory.STORAGE, new BigDecimal("1350000"), 60, mfg);
        Customer customer = new Customer("Nguyễn Văn Minh", "0912345678");
        UserAccount staff = new UserAccount("Minh Anh", "nv.minhanh", "hash", Role.SALES_STAFF);

        Invoice invoice = new Invoice("HD0099", LocalDateTime.now(), customer, staff);

        InvoiceItem ramLine = invoice.addItem(ram, 2);
        invoice.addItem(ssd, 1);

        assertThat(invoice.isEmpty()).isFalse();
        assertThat(invoice.getItems()).hasSize(2);
        assertThat(ramLine.getLineTotal()).isEqualByComparingTo("1900000");
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo("3250000");

        ram.setSellingPrice(new BigDecimal("1200000"));
        assertThat(ramLine.getUnitPrice()).isEqualByComparingTo("950000");
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo("3250000");
    }
}

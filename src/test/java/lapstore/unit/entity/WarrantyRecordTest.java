package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class WarrantyRecordTest {

    private InvoiceItem sampleInvoiceItem(int warrantyMonths) {
        Manufacturer mfg = new Manufacturer("Samsung", "SSD");
        Product ssd = new Product("SP-005", "SSD 512GB", ProductCategory.STORAGE, new BigDecimal("1350000"), warrantyMonths, mfg);
        Customer c = new Customer("Bảo", "0987654321");
        UserAccount u = new UserAccount("Admin", "admin", "h", Role.ADMIN);
        Invoice inv = new Invoice("HD0010", LocalDateTime.of(2025, 1, 15, 10, 0), c, u);
        return inv.addItem(ssd, 1);
    }

    @Test
    void getStatus_shouldBeValidBeforeAndOnExpiryDateAndExpiredOneDayAfter() {
        InvoiceItem line = sampleInvoiceItem(24);
        WarrantyRecord record = new WarrantyRecord(line, LocalDate.of(2025, 1, 15), 24);

        assertThat(record.getInvoiceItem()).isSameAs(line);
        assertThat(record.getStartDate()).isEqualTo(LocalDate.of(2025, 1, 15));
        assertThat(record.getExpiryDate()).isEqualTo(LocalDate.of(2027, 1, 15));
        assertThat(record.getStatus(LocalDate.of(2025, 1, 15))).isEqualTo(WarrantyStatus.VALID);
        assertThat(record.getStatus(LocalDate.of(2026, 12, 29))).isEqualTo(WarrantyStatus.VALID);
        assertThat(record.getStatus(LocalDate.of(2027, 1, 15))).isEqualTo(WarrantyStatus.VALID);
        assertThat(record.getStatus(LocalDate.of(2027, 1, 16))).isEqualTo(WarrantyStatus.EXPIRED);
    }

    @Test
    void constructor_shouldHandleEndOfMonthAndLeapYearWarrantyExpiry() {
        InvoiceItem line = sampleInvoiceItem(12);
        WarrantyRecord leapRecord = new WarrantyRecord(line, LocalDate.of(2024, 2, 29), 12);

        assertThat(leapRecord.getExpiryDate()).isEqualTo(LocalDate.of(2025, 2, 28));
        assertThat(leapRecord.getStatus(LocalDate.of(2025, 2, 28))).isEqualTo(WarrantyStatus.VALID);
        assertThat(leapRecord.getStatus(LocalDate.of(2025, 3, 1))).isEqualTo(WarrantyStatus.EXPIRED);
    }

    @ParameterizedTest
    @CsvSource({
        "2026-01-01, 12, 2026-12-31, VALID",
        "2026-01-01, 12, 2027-01-01, VALID",
        "2026-01-01, 12, 2027-01-02, EXPIRED",
        "2024-06-15, 36, 2027-06-15, VALID",
        "2024-06-15, 36, 2027-06-16, EXPIRED",
        "2023-03-31, 60, 2028-03-31, VALID",
        "2023-03-31, 60, 2028-04-01, EXPIRED"
    })
    void getStatus_shouldMatchExpectedStatusAcrossWarrantyDurations(
            LocalDate startDate, int months, LocalDate checkDate, WarrantyStatus expected) {
        WarrantyRecord record = new WarrantyRecord(sampleInvoiceItem(months), startDate, months);
        assertThat(record.getStatus(checkDate)).isEqualTo(expected);
    }
}
